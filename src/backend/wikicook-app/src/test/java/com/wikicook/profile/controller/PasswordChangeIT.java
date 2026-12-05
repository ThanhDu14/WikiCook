package com.wikicook.profile.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import com.wikicook.support.AuthTestSupport.SignedIn;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Spec 011 T074 (US3-1, US3-3, US3-5, US3-6, Edge: Stale tab, Edge: Repeated clicks, FR-027 - FR-029), with the real
 * security and real JWTs: {@code POST /me/password} and {@code POST /me/password/initial}.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class PasswordChangeIT extends AbstractPostgresIT {

    private static final String CURRENT = "Current-pass-1";
    private static final String NEXT = "Banhmi2026new";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    AuthTestSupport support;

    @Autowired
    ObjectMapper json;

    private String email;
    private long userId;
    private SignedIn me;

    @BeforeEach
    void setUp() {
        support.resetThrottle();
        email = AuthTestSupport.uniqueEmail();
        userId = support.userWithPassword(email, CURRENT, Role.MEMBER, AccountStatus.ACTIVE, true);
        me = signedIn(userId);
    }

    private SignedIn signedIn(long id) {
        long session = support.session(id);
        return new SignedIn(id, session, support.jwt(id, session));
    }

    private MockHttpServletResponse change(SignedIn who, String current, String next, String confirm) throws Exception {
        return mvc.perform(post("/api/v1/me/password").header("Authorization", who.bearer()).contentType("application/json")
                .content("{\"currentPassword\":\"%s\",\"newPassword\":\"%s\",\"confirmPassword\":\"%s\"}".formatted(current, next,
                        confirm))).andReturn().getResponse();
    }

    private MockHttpServletResponse setInitial(SignedIn who, String next, String confirm) throws Exception {
        return mvc.perform(post("/api/v1/me/password/initial").header("Authorization", who.bearer())
                .contentType("application/json")
                .content("{\"newPassword\":\"%s\",\"confirmPassword\":\"%s\"}".formatted(next, confirm))).andReturn().getResponse();
    }

    private String codeOf(MockHttpServletResponse response) throws Exception {
        return json.readTree(response.getContentAsString()).path("code").asText();
    }

    private int signIn(String password) throws Exception {
        return mvc.perform(post("/api/v1/auth/login").contentType("application/json")
                .content("{\"email\":\"%s\",\"password\":\"%s\",\"rememberMe\":false}".formatted(email, password)))
                .andReturn().getResponse().getStatus();
    }

    private String hash() {
        return jdbc.queryForObject("SELECT password_hash FROM users WHERE id = ?", String.class, userId);
    }

    // --- change ----------------------------------------------------------------------------------------------

    @Test
    @DisplayName("US3-1, FR-027: the right current password and a good new one: 204, the new password signs in, the old one does not")
    void changes() throws Exception {
        assertThat(change(me, CURRENT, NEXT, NEXT).getStatus()).isEqualTo(204);

        assertThat(signIn(NEXT)).isEqualTo(200);
        assertThat(signIn(CURRENT)).isEqualTo(401);
    }

    @Test
    @DisplayName("US3-2: a wrong current password is 422 INVALID_CURRENT_PASSWORD with a generic message, the hash is unchanged")
    void wrongCurrent() throws Exception {
        String before = hash();

        MockHttpServletResponse response = change(me, "Wrong-pass-9", NEXT, NEXT);

        assertThat(response.getStatus()).isEqualTo(422);
        assertThat(codeOf(response)).isEqualTo("INVALID_CURRENT_PASSWORD");
        assertThat(response.getContentAsString()).doesNotContain("Wrong-pass-9");
        assertThat(hash()).isEqualTo(before);
    }

    @Test
    @DisplayName("US3-3: a new password that breaks the rules of spec 010 is 400 VALIDATION_ERROR on newPassword; nothing changes")
    void rulesBroken() throws Exception {
        String before = hash();

        MockHttpServletResponse tooShort = change(me, CURRENT, "ab1", "ab1");
        MockHttpServletResponse noDigit = change(me, CURRENT, "onlyletters", "onlyletters");
        MockHttpServletResponse mismatch = change(me, CURRENT, NEXT, NEXT + "x");

        assertThat(tooShort.getStatus()).isEqualTo(400);
        JsonNode errors = json.readTree(tooShort.getContentAsString()).path("errors");
        assertThat(errors.toString()).contains("\"field\":\"newPassword\"").contains("PASSWORD_TOO_SHORT");
        assertThat(json.readTree(noDigit.getContentAsString()).path("errors").toString()).contains("PASSWORD_NO_DIGIT");
        assertThat(mismatch.getStatus()).isEqualTo(400);
        assertThat(json.readTree(mismatch.getContentAsString()).path("errors").toString()).contains("confirmPassword");
        assertThat(hash()).isEqualTo(before);
    }

    @Test
    @DisplayName("US3-3: the same password as the current one is 422 PASSWORD_SAME_AS_CURRENT")
    void sameAsCurrent() throws Exception {
        MockHttpServletResponse response = change(me, CURRENT, CURRENT, CURRENT);

        assertThat(response.getStatus()).isEqualTo(422);
        assertThat(codeOf(response)).isEqualTo("PASSWORD_SAME_AS_CURRENT");
    }

    @Test
    @DisplayName("FR-004: the email address is not accepted as the new password")
    void emailAsPassword() throws Exception {
        long id = support.userWithPassword("name1@example.com", CURRENT, Role.MEMBER, AccountStatus.ACTIVE, true);

        MockHttpServletResponse response = change(signedIn(id), CURRENT, "name1@example.com", "name1@example.com");

        assertThat(response.getStatus()).isEqualTo(400);
        assertThat(response.getContentAsString()).contains("PASSWORD_EQUALS_EMAIL");
    }

    // --- set the first password ------------------------------------------------------------------------------

    private SignedIn googleOnly() {
        long id = support.createUser(Role.MEMBER, AccountStatus.ACTIVE, true);
        jdbc.update("UPDATE users SET password_hash = NULL, google_sub = ? WHERE id = ?", "google-sub-" + id, id);
        email = jdbc.queryForObject("SELECT email FROM users WHERE id = ?", String.class, id);
        userId = id;
        return signedIn(id);
    }

    @Test
    @DisplayName("US3-5, Edge: Stale tab: an account without a password gets 409 PASSWORD_NOT_SET on change; the page switches to Set password")
    void changeWithoutPassword() throws Exception {
        SignedIn google = googleOnly();

        MockHttpServletResponse response = change(google, "anything-1", NEXT, NEXT);

        assertThat(response.getStatus()).isEqualTo(409);
        assertThat(codeOf(response)).isEqualTo("PASSWORD_NOT_SET");
    }

    @Test
    @DisplayName("US3-6: setting the first password without a recent re-authentication is 403 REAUTH_REQUIRED; with one it works once")
    void setFirstPassword() throws Exception {
        SignedIn google = googleOnly();

        MockHttpServletResponse notYet = setInitial(google, NEXT, NEXT);
        assertThat(notYet.getStatus()).isEqualTo(403);
        assertThat(codeOf(notYet)).isEqualTo("REAUTH_REQUIRED");
        assertThat(hash()).isNull();

        support.reauthenticated(google.sessionId(), Instant.now());
        assertThat(setInitial(google, NEXT, NEXT).getStatus()).isEqualTo(204);

        assertThat(signIn(NEXT)).as("US3-5: the account signs in with email and password now").isEqualTo(200);
        MockHttpServletResponse again = setInitial(google, "Another2026pass", "Another2026pass");
        assertThat(again.getStatus()).isEqualTo(409);
        assertThat(codeOf(again)).isEqualTo("PASSWORD_ALREADY_SET");
    }

    @Test
    @DisplayName("a re-authentication older than 5 minutes does not open the first password")
    void staleReauthentication() throws Exception {
        SignedIn google = googleOnly();
        support.reauthenticated(google.sessionId(), Instant.now().minusSeconds(6 * 60));

        assertThat(codeOf(setInitial(google, NEXT, NEXT))).isEqualTo("REAUTH_REQUIRED");
    }

    @Test
    @DisplayName("Edge: Stale tab: an account that has a password gets 409 PASSWORD_ALREADY_SET on set")
    void setWithPassword() throws Exception {
        support.reauthenticated(me.sessionId(), Instant.now());

        MockHttpServletResponse response = setInitial(me, NEXT, NEXT);

        assertThat(response.getStatus()).isEqualTo(409);
        assertThat(codeOf(response)).isEqualTo("PASSWORD_ALREADY_SET");
    }

    // --- access ----------------------------------------------------------------------------------------------

    @Test
    @DisplayName("no bearer: 401; a suspended or banned account: 403 and nothing changes (Edge: Suspended or banned)")
    void access() throws Exception {
        assertThat(mvc.perform(post("/api/v1/me/password").contentType("application/json")
                .content("{\"currentPassword\":\"a\",\"newPassword\":\"b\",\"confirmPassword\":\"b\"}")).andReturn().getResponse()
                .getStatus()).isEqualTo(401);

        long suspended = support.userWithPassword(AuthTestSupport.uniqueEmail(), CURRENT, Role.MEMBER, AccountStatus.SUSPENDED, true);
        support.sanction(suspended, "spam", Instant.now().plusSeconds(86400));
        SignedIn blocked = signedIn(suspended);
        String before = jdbc.queryForObject("SELECT password_hash FROM users WHERE id = ?", String.class, suspended);

        MockHttpServletResponse response = change(blocked, CURRENT, NEXT, NEXT);

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(codeOf(response)).isEqualTo("ACCOUNT_SUSPENDED");
        assertThat(jdbc.queryForObject("SELECT password_hash FROM users WHERE id = ?", String.class, suspended)).isEqualTo(before);
    }

    // --- repeated clicks -------------------------------------------------------------------------------------

    @Test
    @DisplayName("Edge: Repeated clicks: two changes sent at once, only one wins (the hash is compared when it is written)")
    void twoAtOnce() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            List<Future<Integer>> results = new ArrayList<>();
            for (String next : List.of("First2026pass", "Second2026pass")) {
                Callable<Integer> click = () -> change(me, CURRENT, next, next).getStatus();
                results.add(pool.submit(click));
            }
            List<Integer> statuses = new ArrayList<>();
            for (Future<Integer> result : results) {
                statuses.add(result.get());
            }

            assertThat(statuses).containsExactlyInAnyOrder(204, 422);
        } finally {
            pool.shutdownNow();
        }
    }
}
