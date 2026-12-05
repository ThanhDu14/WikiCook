package com.wikicook.profile.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import com.wikicook.support.AuthTestSupport.SignedIn;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Spec 011 T076, SC-005, US3-4, FR-028: with real JWTs of several sessions, a password change in one ends 100% of the
 * others at their next request and the session that changed it carries on; setting the first password does the same.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class PasswordSessionRevocationIT extends AbstractPostgresIT {

    private static final String CURRENT = "Current-pass-1";
    private static final int OTHER_SESSIONS = 6;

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

    private SignedIn sessionOf(long userId) {
        long session = support.session(userId);
        return new SignedIn(userId, session, support.jwt(userId, session));
    }

    private int me(SignedIn who) throws Exception {
        return mvc.perform(get("/api/v1/auth/me").header("Authorization", who.bearer())).andReturn().getResponse().getStatus();
    }

    @Test
    @DisplayName("SC-005, US3-4: after a change every other session is rejected at its next request, the session that changed it is not")
    void changeEndsTheOthers() throws Exception {
        long user = support.userWithPassword(AuthTestSupport.uniqueEmail(), CURRENT, Role.MEMBER, AccountStatus.ACTIVE, true);
        SignedIn here = sessionOf(user);
        List<SignedIn> others = new ArrayList<>();
        for (int i = 0; i < OTHER_SESSIONS; i++) {
            others.add(sessionOf(user));
        }
        SignedIn bystander = sessionOf(support.createUser(Role.MEMBER, AccountStatus.ACTIVE, true));
        for (SignedIn other : others) {
            assertThat(me(other)).isEqualTo(200);
        }

        int status = mvc.perform(post("/api/v1/me/password").header("Authorization", here.bearer()).contentType("application/json")
                .content("{\"currentPassword\":\"%s\",\"newPassword\":\"Banhmi2026new\",\"confirmPassword\":\"Banhmi2026new\"}"
                        .formatted(CURRENT))).andReturn().getResponse().getStatus();

        assertThat(status).isEqualTo(204);
        for (SignedIn other : others) {
            assertThat(me(other)).as("another session of the same user").isEqualTo(401);
        }
        assertThat(me(here)).as("the session that changed the password").isEqualTo(200);
        assertThat(me(bystander)).as("a session of someone else").isEqualTo(200);
    }

    @Test
    @DisplayName("FR-028: setting the first password also ends the other sessions and keeps this one")
    void setEndsTheOthers() throws Exception {
        long user = support.createUser(Role.MEMBER, AccountStatus.ACTIVE, true);
        jdbc.update("UPDATE users SET password_hash = NULL, google_sub = ? WHERE id = ?", "google-sub-" + user, user);
        SignedIn here = sessionOf(user);
        SignedIn other = sessionOf(user);
        support.reauthenticated(here.sessionId(), Instant.now());

        int status = mvc.perform(post("/api/v1/me/password/initial").header("Authorization", here.bearer())
                .contentType("application/json")
                .content("{\"newPassword\":\"Banhmi2026new\",\"confirmPassword\":\"Banhmi2026new\"}")).andReturn().getResponse()
                .getStatus();

        assertThat(status).isEqualTo(204);
        assertThat(me(other)).isEqualTo(401);
        assertThat(me(here)).isEqualTo(200);
    }

    @Test
    @DisplayName("a refused change (wrong current password) ends no session")
    void refusedChangeKeepsSessions() throws Exception {
        long user = support.userWithPassword(AuthTestSupport.uniqueEmail(), CURRENT, Role.MEMBER, AccountStatus.ACTIVE, true);
        SignedIn here = sessionOf(user);
        SignedIn other = sessionOf(user);

        int status = mvc.perform(post("/api/v1/me/password").header("Authorization", here.bearer()).contentType("application/json")
                .content("{\"currentPassword\":\"Wrong-pass-1\",\"newPassword\":\"Banhmi2026new\",\"confirmPassword\":\"Banhmi2026new\"}"))
                .andReturn().getResponse().getStatus();

        assertThat(status).isEqualTo(422);
        assertThat(me(other)).isEqualTo(200);
    }
}
