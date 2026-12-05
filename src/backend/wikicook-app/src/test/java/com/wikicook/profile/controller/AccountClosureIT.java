package com.wikicook.profile.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.auth.api.BlockedEmails;
import com.wikicook.common.media.MediaStorage;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.profile.support.DeletionFixtures;
import com.wikicook.review.service.StorageService;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import java.time.Instant;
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
 * Spec 011 T090 (US4-11, FR-037b, Edge: Banned deletes): a banned user has no session. After the right password, spec 010
 * hands out a single-use {@code closureToken} (10 minutes) that opens {@code POST /account-closure} and nothing else; it
 * replaces the bearer and the re-authentication. Deleting stores only the hash of the email on the block list.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class AccountClosureIT extends AbstractPostgresIT {

    private static final String PASSWORD = DeletionFixtures.PASSWORD;

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    AuthTestSupport support;

    @Autowired
    MediaStorage avatars;

    @Autowired
    StorageService cooksnapFiles;

    @Autowired
    BlockedEmails blockedEmails;

    @Autowired
    ObjectMapper json;

    private DeletionFixtures fixtures;
    private String email;
    private long userId;

    @BeforeEach
    void setUp() {
        support.resetThrottle();
        fixtures = new DeletionFixtures(jdbc, support, avatars, cooksnapFiles);
        email = AuthTestSupport.uniqueEmail();
        userId = support.userWithPassword(email, PASSWORD, Role.MEMBER, AccountStatus.BANNED, true);
        support.sanction(userId, "Spam", null);
    }

    /** What the banned user does on the sign-in page: 403 ACCOUNT_BANNED with a closureToken. */
    private String closureToken() throws Exception {
        MockHttpServletResponse login = mvc.perform(post("/api/v1/auth/login").contentType("application/json")
                .content("{\"email\":\"%s\",\"password\":\"%s\",\"rememberMe\":false}".formatted(email, PASSWORD))).andReturn()
                .getResponse();
        assertThat(login.getStatus()).isEqualTo(403);
        String token = json.readTree(login.getContentAsString()).path("closureToken").asText(null);
        assertThat(token).isNotBlank();
        return token;
    }

    private MockHttpServletResponse close(String token, String confirmation) throws Exception {
        return mvc.perform(post("/api/v1/account-closure").contentType("application/json")
                .content("{\"closureToken\":\"%s\",\"confirmation\":\"%s\"}".formatted(token, confirmation))).andReturn().getResponse();
    }

    private String code(MockHttpServletResponse response) throws Exception {
        return json.readTree(response.getContentAsString()).path("code").asText();
    }

    @Test
    @DisplayName("US4-11: the token replaces the bearer: 204 without a session; the account is gone, its email hash is on the block list")
    void banned_closes_the_account() throws Exception {
        String token = closureToken();

        MockHttpServletResponse response = close(token, "DELETE");

        assertThat(response.getStatus()).isEqualTo(204);
        assertThat(fixtures.count("SELECT count(*) FROM users WHERE id = ?", userId)).isZero();
        assertThat(blockedEmails.isBlocked(email)).isTrue();
        assertThat(jdbc.queryForList("SELECT * FROM blocked_emails").toString()).as("no plain email is stored").doesNotContain(email);
    }

    @Test
    @DisplayName("US4-11: registering again with that email is refused (neutral 422 REGISTRATION_REFUSED)")
    void cannotRegisterAgain() throws Exception {
        close(closureToken(), "DELETE");

        MockHttpServletResponse register = mvc.perform(post("/api/v1/auth/register").contentType("application/json")
                .content("{\"email\":\"%s\",\"password\":\"Banhmi2026new\",\"confirmPassword\":\"Banhmi2026new\",\"displayName\":\"Again\"}".formatted(email)))
                .andReturn().getResponse();

        assertThat(register.getStatus()).isEqualTo(422);
        assertThat(code(register)).isEqualTo("REGISTRATION_REFUSED");
    }

    @Test
    @DisplayName("the token works once: the second use is 410 TOKEN_INVALID")
    void tokenIsSingleUse() throws Exception {
        String token = closureToken();
        assertThat(close(token, "DELETE").getStatus()).isEqualTo(204);

        MockHttpServletResponse again = close(token, "DELETE");

        assertThat(again.getStatus()).isEqualTo(410);
        assertThat(code(again)).isEqualTo("TOKEN_INVALID");
    }

    @Test
    @DisplayName("a token that was never issued is 410; a wrong word is 422 and does not spend the token")
    void wrongTokenAndWord() throws Exception {
        assertThat(close("not-a-token", "DELETE").getStatus()).isEqualTo(410);

        String token = closureToken();
        MockHttpServletResponse wrongWord = close(token, "delete");
        assertThat(wrongWord.getStatus()).isEqualTo(422);
        assertThat(code(wrongWord)).isEqualTo("CONFIRMATION_MISMATCH");
        assertThat(close(token, "DELETE").getStatus()).as("the token is still good").isEqualTo(204);
    }

    @Test
    @DisplayName("Edge: Banned deletes: a ban lifted while the token is valid is 409 ACCOUNT_STATE_CHANGED and nothing is deleted")
    void banLiftedMeanwhile() throws Exception {
        String token = closureToken();
        jdbc.update("UPDATE users SET status = 'ACTIVE' WHERE id = ?", userId);
        jdbc.update("UPDATE user_suspensions SET lifted_at = now(), lift_reason = 'LIFTED' WHERE user_id = ?", userId);

        MockHttpServletResponse response = close(token, "DELETE");

        assertThat(response.getStatus()).isEqualTo(409);
        assertThat(code(response)).isEqualTo("ACCOUNT_STATE_CHANGED");
        assertThat(fixtures.count("SELECT count(*) FROM users WHERE id = ?", userId)).isEqualTo(1);
        assertThat(blockedEmails.isBlocked(email)).isFalse();
    }

    @Test
    @DisplayName("Edge: Banned deletes: an account suspended meanwhile (no longer banned) is refused with 403 ACCOUNT_SUSPENDED")
    void suspendedMeanwhile() throws Exception {
        String token = closureToken();
        jdbc.update("UPDATE user_suspensions SET lifted_at = now(), lift_reason = 'LIFTED' WHERE user_id = ?", userId);
        jdbc.update("UPDATE users SET status = 'SUSPENDED' WHERE id = ?", userId);
        support.sanction(userId, "Again", Instant.now().plusSeconds(86400));

        MockHttpServletResponse response = close(token, "DELETE");

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(code(response)).isEqualTo("ACCOUNT_SUSPENDED");
        assertThat(fixtures.count("SELECT count(*) FROM users WHERE id = ?", userId)).isEqualTo(1);
    }

    @Test
    @DisplayName("the closure token is not a bearer: it opens no other API")
    void tokenIsNotABearer() throws Exception {
        String token = closureToken();

        int status = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/v1/me/profile")
                .header("Authorization", "Bearer " + token)).andReturn().getResponse().getStatus();

        assertThat(status).isEqualTo(401);
    }
}
