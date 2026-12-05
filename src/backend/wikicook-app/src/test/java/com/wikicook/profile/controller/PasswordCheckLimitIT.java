package com.wikicook.profile.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.fasterxml.jackson.databind.JsonNode;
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
 * Spec 011 T075 (US3-2, FR-030, OQ-011-04, OQ-011-05): the fifth wrong current password within 15 minutes is still 422;
 * the next try is 429 PASSWORD_CHECK_LIMITED with {@code retryAfterSeconds}, before the password is even compared; signing
 * in is not affected; the counter is the one of spec 010 FR-022b.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class PasswordCheckLimitIT extends AbstractPostgresIT {

    private static final String CURRENT = "Current-pass-1";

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
        userId = support.userWithPassword(email, CURRENT, Role.MEMBER, AccountStatus.ACTIVE, true);
        bearer = "Bearer " + support.jwt(userId, support.session(userId));
    }

    private MockHttpServletResponse change(String current) throws Exception {
        return mvc.perform(post("/api/v1/me/password").header("Authorization", bearer).contentType("application/json")
                .content("{\"currentPassword\":\"%s\",\"newPassword\":\"Banhmi2026new\",\"confirmPassword\":\"Banhmi2026new\"}"
                        .formatted(current))).andReturn().getResponse();
    }

    @Test
    @DisplayName("US3-2: five wrong passwords are 422, the sixth try is 429 with retryAfterSeconds even if it is the right password")
    void fiveThenLimited() throws Exception {
        for (int i = 0; i < 5; i++) {
            MockHttpServletResponse wrong = change("Wrong-pass-" + i);
            assertThat(wrong.getStatus()).as("wrong password " + (i + 1)).isEqualTo(422);
            assertThat(json.readTree(wrong.getContentAsString()).path("code").asText()).isEqualTo("INVALID_CURRENT_PASSWORD");
        }

        MockHttpServletResponse limited = change(CURRENT);

        assertThat(limited.getStatus()).isEqualTo(429);
        JsonNode body = json.readTree(limited.getContentAsString());
        assertThat(body.path("code").asText()).isEqualTo("PASSWORD_CHECK_LIMITED");
        assertThat(body.path("retryAfterSeconds").asLong()).isPositive();
        assertThat(jdbc.queryForObject("SELECT password_hash FROM users WHERE id = ?", String.class, userId))
                .as("nothing was changed").isNotBlank();
        assertThat(mvc.perform(post("/api/v1/auth/login").contentType("application/json")
                .content("{\"email\":\"%s\",\"password\":\"%s\",\"rememberMe\":false}".formatted(email, CURRENT)))
                .andReturn().getResponse().getStatus()).as("signing in is not affected").isEqualTo(200);
    }

    @Test
    @DisplayName("FR-030: after 15 minutes the change works again")
    void opensAgain() throws Exception {
        for (int i = 0; i < 5; i++) {
            change("Wrong-pass-" + i);
        }
        assertThat(change(CURRENT).getStatus()).isEqualTo(429);
        jdbc.update("UPDATE password_check_failures SET created_at = created_at - interval '16 minutes' WHERE user_id = ?", userId);

        assertThat(change(CURRENT).getStatus()).isEqualTo(204);
    }
}
