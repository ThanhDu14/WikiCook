package com.wikicook.profile.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Spec 011 T077, FR-042, NFR-004: a password change and the first password each leave exactly one audit entry
 * ({@code PASSWORD_CHANGED}, {@code PASSWORD_SET}) with no details, and no password, new or old, reaches the log.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
@ExtendWith(OutputCaptureExtension.class)
class PasswordAuditIT extends AbstractPostgresIT {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    AuthTestSupport support;

    @BeforeEach
    void setUp() {
        support.resetThrottle();
    }

    private List<Map<String, Object>> audit(String action, long userId) {
        return jdbc.queryForList("SELECT actor_id, target_id, details::text AS details FROM audit_logs WHERE action = ? AND target_id = ?",
                action, userId);
    }

    @Test
    @DisplayName("FR-042: PASSWORD_CHANGED is written once, with the user as actor and target, and no details; no password in the log")
    void changeIsAudited(CapturedOutput output) throws Exception {
        long user = support.userWithPassword(AuthTestSupport.uniqueEmail(), "Old-secret-pass-1", Role.MEMBER, AccountStatus.ACTIVE, true);
        String bearer = "Bearer " + support.jwt(user, support.session(user));

        int status = mvc.perform(post("/api/v1/me/password").header("Authorization", bearer).contentType("application/json")
                .content("{\"currentPassword\":\"Old-secret-pass-1\",\"newPassword\":\"New-secret-pass-2\",\"confirmPassword\":\"New-secret-pass-2\"}"))
                .andReturn().getResponse().getStatus();

        assertThat(status).isEqualTo(204);
        List<Map<String, Object>> rows = audit("PASSWORD_CHANGED", user);
        assertThat(rows).hasSize(1);
        assertThat(rows.get(0).get("actor_id")).isEqualTo(user);
        assertThat(String.valueOf(rows.get(0).get("details"))).isIn("null", "{}");
        assertThat(output.getAll()).doesNotContain("Old-secret-pass-1").doesNotContain("New-secret-pass-2");
    }

    @Test
    @DisplayName("FR-042: PASSWORD_SET is written once for the first password; a refused change writes nothing")
    void setIsAudited(CapturedOutput output) throws Exception {
        long user = support.createUser(Role.MEMBER, AccountStatus.ACTIVE, true);
        jdbc.update("UPDATE users SET password_hash = NULL, google_sub = ? WHERE id = ?", "google-sub-" + user, user);
        long session = support.session(user);
        support.reauthenticated(session, Instant.now());
        String bearer = "Bearer " + support.jwt(user, session);

        mvc.perform(post("/api/v1/me/password").header("Authorization", bearer).contentType("application/json")
                .content("{\"currentPassword\":\"nothing-1\",\"newPassword\":\"First-secret-pass-3\",\"confirmPassword\":\"First-secret-pass-3\"}"));
        int status = mvc.perform(post("/api/v1/me/password/initial").header("Authorization", bearer).contentType("application/json")
                .content("{\"newPassword\":\"First-secret-pass-3\",\"confirmPassword\":\"First-secret-pass-3\"}")).andReturn()
                .getResponse().getStatus();

        assertThat(status).isEqualTo(204);
        assertThat(audit("PASSWORD_SET", user)).hasSize(1);
        assertThat(audit("PASSWORD_CHANGED", user)).isEmpty();
        assertThat(output.getAll()).doesNotContain("First-secret-pass-3").doesNotContain("nothing-1");
    }
}
