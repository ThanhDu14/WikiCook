package com.wikicook.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.auth.api.PasswordService;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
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
 * Spec 010 T158a, FR-022b, research R17: one counter per user for every proof of the current password while signed in
 * ({@code PasswordService.checkCurrent} for 011 and {@code POST /auth/reauthenticate}), apart from the sign-in counter.
 * Five wrong passwords in 15 minutes close it for 15 minutes from the fifth, stating when to retry; the right one
 * clears it; parallel requests cannot get more than five comparisons; signing in is never locked by it.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class PasswordCheckLimiterIT extends AbstractPostgresIT {

    private static final String PASSWORD = "Correct-horse-1";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    AuthTestSupport support;

    @Autowired
    PasswordService passwords;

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
        return mvc.perform(post("/api/v1/auth/reauthenticate").header("Authorization", bearer)
                .contentType("application/json").content("{\"password\":\"%s\"}".formatted(password))).andReturn().getResponse();
    }

    private long failures() {
        return jdbc.queryForObject("SELECT count(*) FROM password_check_failures WHERE user_id = ?", Long.class, userId);
    }

    private void ageFailures(int minutes) {
        jdbc.update("UPDATE password_check_failures SET created_at = created_at - make_interval(mins => ?) WHERE user_id = ?",
                minutes, userId);
    }

    @Test
    @DisplayName("FR-022b: the sixth try after five wrong ones is 429 PASSWORD_CHECK_LIMITED with retryAfterSeconds, even with the right password")
    void sixthIsRefused() throws Exception {
        for (int i = 0; i < 5; i++) {
            assertThat(reauthenticate("Wrong-password-" + i).getStatus()).as("wrong try " + i).isEqualTo(401);
        }

        MockHttpServletResponse sixth = reauthenticate(PASSWORD);

        assertThat(sixth.getStatus()).isEqualTo(429);
        JsonNode body = json.readTree(sixth.getContentAsString());
        assertThat(body.path("code").asText()).isEqualTo("PASSWORD_CHECK_LIMITED");
        assertThat(body.path("retryAfterSeconds").asLong()).isBetween(14L * 60, 15L * 60);
        assertThat(sixth.getHeader("Retry-After")).isNotNull();
        assertThat(failures()).as("a refused try is not stored, so it cannot extend the wait").isEqualTo(5);
        assertThat(jdbc.queryForObject("SELECT reauthenticated_at IS NULL FROM user_sessions WHERE user_id = ?", Boolean.class,
                userId)).as("the right password was not even compared").isTrue();
    }

    @Test
    @DisplayName("FR-030: PasswordService.checkCurrent and /auth/reauthenticate share the counter")
    void sharedCounter() throws Exception {
        for (int i = 0; i < 3; i++) {
            assertThat(passwords.checkCurrent(userId, "Wrong-password-" + i)).isFalse();
        }
        assertThat(reauthenticate("Wrong-password-x").getStatus()).isEqualTo(401);
        assertThat(reauthenticate("Wrong-password-y").getStatus()).isEqualTo(401);

        assertThat(reauthenticate(PASSWORD).getStatus()).isEqualTo(429);
        org.junit.jupiter.api.Assertions.assertThrows(AuthException.class, () -> passwords.checkCurrent(userId, PASSWORD));
    }

    @Test
    @DisplayName("it opens again 15 minutes after the fifth wrong password")
    void opensAfterFifteenMinutes() throws Exception {
        for (int i = 0; i < 5; i++) {
            reauthenticate("Wrong-password-" + i);
        }
        assertThat(reauthenticate(PASSWORD).getStatus()).isEqualTo(429);

        ageFailures(16);

        assertThat(reauthenticate(PASSWORD).getStatus()).isEqualTo(204);
    }

    @Test
    @DisplayName("five wrong passwords spread over more than 15 minutes do not close it")
    void slowGuessingIsNotAWindow() throws Exception {
        for (int i = 0; i < 4; i++) {
            reauthenticate("Wrong-password-" + i);
        }
        ageFailures(20);
        reauthenticate("Wrong-password-4");
        // five rows now, the oldest four 20 minutes older than the newest: not "within 15 minutes"
        assertThat(reauthenticate("Wrong-password-5").getStatus()).isEqualTo(401);
    }

    @Test
    @DisplayName("the right password clears the counter")
    void rightPasswordClears() throws Exception {
        for (int i = 0; i < 4; i++) {
            reauthenticate("Wrong-password-" + i);
        }
        assertThat(reauthenticate(PASSWORD).getStatus()).isEqualTo(204);
        assertThat(failures()).isZero();

        for (int i = 0; i < 4; i++) {
            assertThat(reauthenticate("Wrong-password-again-" + i).getStatus()).isEqualTo(401);
        }
    }

    @Test
    @DisplayName("parallel wrong passwords cannot be compared more than five times")
    void parallelTriesAreCapped() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(10);
        try {
            List<Future<Integer>> results = new ArrayList<>();
            for (int i = 0; i < 12; i++) {
                String password = "Wrong-password-" + i;
                Callable<Integer> attempt = () -> reauthenticate(password).getStatus();
                results.add(pool.submit(attempt));
            }
            int unauthorized = 0;
            int limited = 0;
            for (Future<Integer> result : results) {
                int status = result.get();
                if (status == 401) {
                    unauthorized++;
                } else if (status == 429) {
                    limited++;
                }
            }
            assertThat(unauthorized).isEqualTo(5);
            assertThat(limited).isEqualTo(7);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("OQ-011-05: the counter never locks signing in")
    void signInIsNotLocked() throws Exception {
        for (int i = 0; i < 6; i++) {
            reauthenticate("Wrong-password-" + i);
        }

        MockHttpServletResponse login = mvc.perform(post("/api/v1/auth/login").contentType("application/json")
                .content("{\"email\":\"%s\",\"password\":\"%s\",\"rememberMe\":false}".formatted(email, PASSWORD)))
                .andReturn().getResponse();

        assertThat(login.getStatus()).isEqualTo(200);
        assertThat(jdbc.queryForObject("SELECT locked_until IS NULL FROM users WHERE id = ?", Boolean.class, userId)).isTrue();
    }

    @Test
    @DisplayName("an account without a password (Google only) has nothing to guess: it is refused and nothing is counted")
    void noPasswordCountsNothing() {
        long googleOnly = support.createUser(Role.MEMBER, AccountStatus.ACTIVE, true);
        jdbc.update("UPDATE users SET password_hash = NULL WHERE id = ?", googleOnly);

        for (int i = 0; i < 7; i++) {
            assertThat(passwords.checkCurrent(googleOnly, "anything-" + i)).isFalse();
        }

        assertThat(jdbc.queryForObject("SELECT count(*) FROM password_check_failures WHERE user_id = ?", Long.class, googleOnly))
                .isZero();
    }
}
