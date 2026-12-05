package com.wikicook.profile.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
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
 * Spec 011 T093, US4-13, FR-030: the wrong passwords of {@code POST /auth/reauthenticate} (the first step of the deletion
 * screen) and of "change password" are one counter. After five, the next try is 429 PASSWORD_CHECK_LIMITED, nothing is
 * deleted, and signing in is not affected.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class DeletionReauthLimitIT extends AbstractPostgresIT {

    private static final String PASSWORD = "Current-pass-1";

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
    private String bearer;

    @BeforeEach
    void setUp() {
        support.resetThrottle();
        email = AuthTestSupport.uniqueEmail();
        userId = support.userWithPassword(email, PASSWORD, Role.MEMBER, AccountStatus.ACTIVE, true);
        bearer = "Bearer " + support.jwt(userId, support.session(userId));
    }

    private MockHttpServletResponse reauthenticate(String password) throws Exception {
        return mvc.perform(post("/api/v1/auth/reauthenticate").header("Authorization", bearer).contentType("application/json")
                .content("{\"password\":\"%s\"}".formatted(password))).andReturn().getResponse();
    }

    private MockHttpServletResponse changePassword(String current) throws Exception {
        return mvc.perform(post("/api/v1/me/password").header("Authorization", bearer).contentType("application/json")
                .content("{\"currentPassword\":\"%s\",\"newPassword\":\"Banhmi2026new\",\"confirmPassword\":\"Banhmi2026new\"}"
                        .formatted(current))).andReturn().getResponse();
    }

    private MockHttpServletResponse deleteAccount() throws Exception {
        return mvc.perform(post("/api/v1/me/deletion").header("Authorization", bearer).contentType("application/json")
                .content("{\"confirmation\":\"DELETE\"}")).andReturn().getResponse();
    }

    @Test
    @DisplayName("US4-13, FR-030: three wrong passwords at the deletion screen and two at change password: the next re-authentication is 429")
    void oneCounterForBoth() throws Exception {
        for (int i = 0; i < 3; i++) {
            assertThat(reauthenticate("Wrong-pass-" + i).getStatus()).isEqualTo(401);
        }
        for (int i = 0; i < 2; i++) {
            assertThat(changePassword("Wrong-pass-c" + i).getStatus()).isEqualTo(422);
        }

        MockHttpServletResponse limited = reauthenticate(PASSWORD);

        assertThat(limited.getStatus()).isEqualTo(429);
        assertThat(json.readTree(limited.getContentAsString()).path("code").asText()).isEqualTo("PASSWORD_CHECK_LIMITED");
        assertThat(json.readTree(limited.getContentAsString()).path("retryAfterSeconds").asLong()).isPositive();
    }

    @Test
    @DisplayName("US4-13: after five wrong ones nothing is deleted (no re-authentication), and signing in still works")
    void nothingIsDeletedAndSignInIsFree() throws Exception {
        for (int i = 0; i < 5; i++) {
            reauthenticate("Wrong-pass-" + i);
        }

        assertThat(reauthenticate(PASSWORD).getStatus()).isEqualTo(429);
        MockHttpServletResponse deletion = deleteAccount();

        assertThat(deletion.getStatus()).isEqualTo(403);
        assertThat(json.readTree(deletion.getContentAsString()).path("code").asText()).isEqualTo("REAUTH_REQUIRED");
        assertThat(jdbc.queryForObject("SELECT count(*) FROM users WHERE id = ?", Long.class, userId)).isEqualTo(1);
        assertThat(mvc.perform(post("/api/v1/auth/login").contentType("application/json")
                .content("{\"email\":\"%s\",\"password\":\"%s\",\"rememberMe\":false}".formatted(email, PASSWORD))).andReturn()
                .getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    @DisplayName("the right password re-authenticates and then the deletion works")
    void rightPasswordThenDelete() throws Exception {
        assertThat(reauthenticate(PASSWORD).getStatus()).isEqualTo(204);

        assertThat(deleteAccount().getStatus()).isEqualTo(204);
    }
}
