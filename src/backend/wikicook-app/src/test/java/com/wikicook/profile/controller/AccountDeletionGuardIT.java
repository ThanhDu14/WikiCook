package com.wikicook.profile.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.common.media.MediaStorage;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.profile.support.DeletionFixtures;
import com.wikicook.profile.support.DeletionFixtures.Seeded;
import com.wikicook.review.service.StorageService;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import com.wikicook.support.AuthTestSupport.SignedIn;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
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
 * Spec 011 T089 (US4-2, US4-8, US4-10, Edge: Suspended deletes): what stops a deletion, and that a refusal changes nothing.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class AccountDeletionGuardIT extends AbstractPostgresIT {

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
    ObjectMapper json;

    private DeletionFixtures fixtures;

    @BeforeEach
    void setUp() {
        support.resetThrottle();
        fixtures = new DeletionFixtures(jdbc, support, avatars, cooksnapFiles);
        // an Administrator of an earlier test would hide the "last one" rule
        jdbc.update("UPDATE users SET role = 'MEMBER' WHERE role = 'ADMINISTRATOR'");
    }

    private MockHttpServletResponse delete(SignedIn who, String confirmation) throws Exception {
        return mvc.perform(post("/api/v1/me/deletion").header("Authorization", who.bearer()).contentType("application/json")
                .content("{\"confirmation\":\"%s\"}".formatted(confirmation))).andReturn().getResponse();
    }

    private String code(MockHttpServletResponse response) throws Exception {
        return json.readTree(response.getContentAsString()).path("code").asText();
    }

    @Test
    @DisplayName("US4-2: the wrong word is 422 CONFIRMATION_MISMATCH and nothing is deleted")
    void wrongWord() throws Exception {
        Seeded seeded = fixtures.seed();

        for (String word : new String[] {"delete", "XÓA", "DELETE "}) {
            MockHttpServletResponse response = delete(seeded.me(), word);
            assertThat(response.getStatus()).as(word).isEqualTo(422);
            assertThat(code(response)).isEqualTo("CONFIRMATION_MISMATCH");
        }

        assertThat(fixtures.count("SELECT count(*) FROM users WHERE id = ?", seeded.me().userId())).isEqualTo(1);
        assertThat(fixtures.count("SELECT count(*) FROM recipes WHERE id = ?", seeded.draft())).isEqualTo(1);
    }

    @Test
    @DisplayName("US4-2: without a re-authentication in the last 5 minutes it is 403 REAUTH_REQUIRED and nothing is deleted")
    void noReauthentication() throws Exception {
        Seeded seeded = fixtures.seed();
        jdbc.update("UPDATE user_sessions SET reauthenticated_at = NULL WHERE id = ?", seeded.me().sessionId());

        MockHttpServletResponse response = delete(seeded.me(), "DELETE");

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(code(response)).isEqualTo("REAUTH_REQUIRED");
        assertThat(fixtures.count("SELECT count(*) FROM users WHERE id = ?", seeded.me().userId())).isEqualTo(1);

        jdbc.update("UPDATE user_sessions SET reauthenticated_at = now() - interval '6 minutes' WHERE id = ?", seeded.me().sessionId());
        assertThat(code(delete(seeded.me(), "DELETE"))).as("too old").isEqualTo("REAUTH_REQUIRED");
    }

    @Test
    @DisplayName("US4-8, FR-037: the last Administrator gets 409 LAST_ADMINISTRATOR and nothing changes; with another one it works")
    void lastAdministrator() throws Exception {
        long admin = support.createUser(Role.ADMINISTRATOR, AccountStatus.ACTIVE, true);
        long session = support.session(admin);
        support.reauthenticated(session, Instant.now());
        SignedIn me = new SignedIn(admin, session, support.jwt(admin, session));

        MockHttpServletResponse refused = delete(me, "DELETE");

        assertThat(refused.getStatus()).isEqualTo(409);
        assertThat(code(refused)).isEqualTo("LAST_ADMINISTRATOR");
        assertThat(fixtures.count("SELECT count(*) FROM users WHERE id = ?", admin)).isEqualTo(1);

        support.createUser(Role.ADMINISTRATOR, AccountStatus.ACTIVE, true);
        assertThat(delete(me, "DELETE").getStatus()).isEqualTo(204);
    }

    @Test
    @DisplayName("US4-10, FR-037a: a suspended account is refused with endsAt; nothing is deleted")
    void suspendedAccount() throws Exception {
        Seeded seeded = fixtures.seed();
        Instant endsAt = Instant.now().plus(5, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);
        jdbc.update("UPDATE users SET status = 'SUSPENDED' WHERE id = ?", seeded.me().userId());
        support.sanction(seeded.me().userId(), "Spam", endsAt);

        MockHttpServletResponse response = delete(seeded.me(), "DELETE");

        assertThat(response.getStatus()).isEqualTo(403);
        JsonNode body = json.readTree(response.getContentAsString());
        assertThat(body.path("code").asText()).isEqualTo("ACCOUNT_SUSPENDED");
        assertThat(Instant.parse(body.path("endsAt").asText())).isEqualTo(endsAt);
        assertThat(fixtures.count("SELECT count(*) FROM users WHERE id = ?", seeded.me().userId())).isEqualTo(1);
    }

    @Test
    @DisplayName("Edge: Suspended deletes: a suspension that has ended no longer stops the deletion")
    void suspensionOver() throws Exception {
        Seeded seeded = fixtures.seed();
        jdbc.update("UPDATE users SET status = 'SUSPENDED' WHERE id = ?", seeded.me().userId());
        support.sanction(seeded.me().userId(), "Spam", Instant.now().minus(1, ChronoUnit.HOURS));
        // the bearer of an account whose suspension ran out is accepted again after the end is closed (spec 010 R1, R9)
        jdbc.update("UPDATE user_suspensions SET lifted_at = ends_at, lift_reason = 'EXPIRED' WHERE user_id = ?", seeded.me().userId());
        jdbc.update("UPDATE users SET status = 'ACTIVE' WHERE id = ?", seeded.me().userId());

        assertThat(delete(seeded.me(), "DELETE").getStatus()).isEqualTo(204);
    }

    @Test
    @DisplayName("without a bearer: 401; an invalid body: 400")
    void access() throws Exception {
        assertThat(mvc.perform(post("/api/v1/me/deletion").contentType("application/json").content("{\"confirmation\":\"DELETE\"}"))
                .andReturn().getResponse().getStatus()).isEqualTo(401);
        Seeded seeded = fixtures.seed();
        assertThat(mvc.perform(post("/api/v1/me/deletion").header("Authorization", seeded.me().bearer())
                .contentType("application/json").content("{}")).andReturn().getResponse().getStatus()).isEqualTo(400);
    }
}
