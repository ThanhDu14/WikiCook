package com.wikicook.profile.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import com.wikicook.support.AuthTestSupport.SignedIn;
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
 * Spec 011 T114, Edge: Suspended or banned: the bearer of a suspended or banned account is refused (403 ACCOUNT_SUSPENDED
 * with the end date, ACCOUNT_BANNED) at the new write endpoints too: change password, set the first password, delete the
 * account. Nothing is changed. A banned user leaves only through {@code /account-closure} (AccountClosureIT).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class RestrictedAccountWriteIT extends AbstractPostgresIT {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    AuthTestSupport support;

    @Autowired
    ObjectMapper json;

    @BeforeEach
    void setUp() {
        support.resetThrottle();
    }

    private SignedIn restricted(AccountStatus status) {
        long id = support.userWithPassword(AuthTestSupport.uniqueEmail(), "Current-pass-1", Role.MEMBER, status, true);
        support.sanction(id, "Spam", status == AccountStatus.BANNED ? null : Instant.now().plusSeconds(86400));
        long session = support.session(id);
        support.reauthenticated(session, Instant.now());
        return new SignedIn(id, session, support.jwt(id, session));
    }

    private MockHttpServletResponse send(String path, SignedIn who, String body) throws Exception {
        return mvc.perform(post(path).header("Authorization", who.bearer()).contentType("application/json").content(body))
                .andReturn().getResponse();
    }

    private static final String CHANGE = "{\"currentPassword\":\"Current-pass-1\",\"newPassword\":\"Banhmi2026new\",\"confirmPassword\":\"Banhmi2026new\"}";
    private static final String INITIAL = "{\"newPassword\":\"Banhmi2026new\",\"confirmPassword\":\"Banhmi2026new\"}";
    private static final String DELETE = "{\"confirmation\":\"DELETE\"}";

    @Test
    @DisplayName("a suspended account: 403 ACCOUNT_SUSPENDED with endsAt at /me/password, /me/password/initial and /me/deletion")
    void suspended() throws Exception {
        SignedIn who = restricted(AccountStatus.SUSPENDED);

        for (String[] call : new String[][] {{"/api/v1/me/password", CHANGE}, {"/api/v1/me/password/initial", INITIAL},
                {"/api/v1/me/deletion", DELETE}}) {
            MockHttpServletResponse response = send(call[0], who, call[1]);
            assertThat(response.getStatus()).as(call[0]).isEqualTo(403);
            assertThat(json.readTree(response.getContentAsString()).path("code").asText()).isEqualTo("ACCOUNT_SUSPENDED");
            assertThat(json.readTree(response.getContentAsString()).path("endsAt").asText()).isNotBlank();
        }
        assertThat(jdbc.queryForObject("SELECT count(*) FROM users WHERE id = ?", Long.class, who.userId())).isEqualTo(1);
    }

    @Test
    @DisplayName("a banned account: 403 ACCOUNT_BANNED at the same endpoints, nothing is changed")
    void banned() throws Exception {
        SignedIn who = restricted(AccountStatus.BANNED);

        for (String[] call : new String[][] {{"/api/v1/me/password", CHANGE}, {"/api/v1/me/password/initial", INITIAL},
                {"/api/v1/me/deletion", DELETE}}) {
            MockHttpServletResponse response = send(call[0], who, call[1]);
            assertThat(response.getStatus()).as(call[0]).isEqualTo(403);
            assertThat(json.readTree(response.getContentAsString()).path("code").asText()).isEqualTo("ACCOUNT_BANNED");
        }
        assertThat(jdbc.queryForObject("SELECT count(*) FROM users WHERE id = ?", Long.class, who.userId())).isEqualTo(1);
    }
}
