package com.wikicook.auth.job;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import com.wikicook.support.AuthTestSupport.SignedIn;
import java.lang.reflect.Method;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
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
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Spec 010 T155 (FR-013, FR-024a, research R9; 011 FR-037a): a suspension whose {@code ends_at} has passed is closed by
 * the scheduled sweep, and also by the first thing the account does (e-mail sign-in, a request with its old bearer, the
 * deletion of 011), without waiting for the job. The end is closed once: {@code lift_reason = EXPIRED}, status ACTIVE,
 * one {@code SUSPENSION_ENDED} e-mail and one audit row. A suspension that is still running and a ban stay as they were.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class SuspensionExpiryJobIT extends AbstractPostgresIT {

    private static final String PASSWORD = "abc12345";

    @Autowired
    MockMvc mvc;

    @Autowired
    AuthTestSupport support;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    ObjectMapper json;

    @Autowired
    SuspensionExpiryJob job;

    @BeforeEach
    void setUp() {
        support.resetThrottle();
        // earlier ITs leave expired suspensions behind; the sweep would close those too and skew the counts
        jdbc.update("UPDATE users SET status = 'ACTIVE' WHERE status = 'SUSPENDED'");
        jdbc.update("UPDATE user_suspensions SET lifted_at = now(), lift_reason = 'LIFTED' "
                + "WHERE kind = 'SUSPENSION' AND lifted_at IS NULL");
    }

    private static Instant ago() {
        return Instant.now().minus(1, ChronoUnit.HOURS).truncatedTo(ChronoUnit.SECONDS);
    }

    private static Instant ahead() {
        return Instant.now().plus(2, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);
    }

    /** A suspended account (status SUSPENDED, a running suspension ending at {@code endsAt}) that can sign in by password. */
    private long suspended(String email, Instant endsAt) {
        long id = support.userWithPassword(email, PASSWORD, Role.MEMBER, AccountStatus.SUSPENDED, true);
        support.sanction(id, "Spam in reviews", endsAt);
        return id;
    }

    private long suspended(Instant endsAt) {
        return suspended(AuthTestSupport.uniqueEmail(), endsAt);
    }

    private long count(String sql, Object... args) {
        return jdbc.queryForObject(sql, Long.class, args);
    }

    private long outbox(long userId) {
        return count("SELECT count(*) FROM email_outbox WHERE user_id = ? AND template = 'SUSPENSION_ENDED'", userId);
    }

    private long audit(long userId) {
        return count("SELECT count(*) FROM audit_logs WHERE action = 'SUSPENSION_EXPIRED' AND target_id = ?", userId);
    }

    private String status(long userId) {
        return jdbc.queryForObject("SELECT status FROM users WHERE id = ?", String.class, userId);
    }

    private String liftReason(long userId) {
        return jdbc.queryForObject("SELECT lift_reason FROM user_suspensions WHERE user_id = ?", String.class, userId);
    }

    private void assertClosedOnce(long userId) {
        assertThat(status(userId)).isEqualTo("ACTIVE");
        assertThat(liftReason(userId)).isEqualTo("EXPIRED");
        assertThat(count("SELECT count(*) FROM user_suspensions WHERE user_id = ? AND lifted_at = ends_at AND lifted_by IS NULL",
                userId)).isEqualTo(1);
        assertThat(outbox(userId)).as("SUSPENSION_ENDED e-mails").isEqualTo(1);
        assertThat(audit(userId)).as("audit rows").isEqualTo(1);
    }

    private MockHttpServletResponse login(String email, String password) throws Exception {
        return mvc.perform(post("/api/v1/auth/login").contentType("application/json")
                .content(json.writeValueAsString(java.util.Map.of("email", email, "password", password, "rememberMe", false))))
                .andReturn().getResponse();
    }

    private MockHttpServletResponse me(SignedIn who) throws Exception {
        return mvc.perform(get("/api/v1/auth/me").header("Authorization", who.bearer())).andReturn().getResponse();
    }

    private MockHttpServletResponse deleteAccount(SignedIn who) throws Exception {
        return mvc.perform(post("/api/v1/me/deletion").header("Authorization", who.bearer())
                .contentType("application/json").content("{\"confirmation\":\"DELETE\"}")).andReturn().getResponse();
    }

    private String code(MockHttpServletResponse response) throws Exception {
        return json.readTree(response.getContentAsString()).path("code").asText();
    }

    /** The account the suspension was made for, with a session that was not revoked, as in a stack seeded by SQL. */
    private SignedIn withOpenSession(long userId) {
        long sessionId = support.session(userId);
        return new SignedIn(userId, sessionId, support.jwt(userId, sessionId));
    }

    @Test
    @DisplayName("R9: the sweep is scheduled every 5 minutes and is switched off by wikicook.auth.jobs.enabled")
    void sweepIsScheduledEveryFiveMinutes() throws Exception {
        Method scheduled = SuspensionExpiryJob.class.getMethod("scheduled");
        Scheduled annotation = scheduled.getAnnotation(Scheduled.class);

        assertThat(annotation).as("@Scheduled on scheduled()").isNotNull();
        assertThat(annotation.cron()).isEqualTo("0 */5 * * * *");
        assertThat(annotation.zone()).isEqualTo("Asia/Ho_Chi_Minh");

        long expired = suspended(ago());
        job.scheduled(); // tests run with wikicook.auth.jobs.enabled = false: the schedule does nothing
        assertThat(status(expired)).isEqualTo("SUSPENDED");
    }

    @Test
    @DisplayName("Q24, FR-024a: one sweep closes every expired suspension, and only those")
    void sweepClosesEveryExpiredSuspension() {
        List<Long> expired = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            expired.add(suspended(ago()));
        }
        long running = suspended(ahead());
        long banned = support.createUser(Role.MEMBER, AccountStatus.BANNED, true);
        support.sanction(banned, "Fraud", null);

        int closed = job.run();

        assertThat(closed).isEqualTo(5);
        expired.forEach(this::assertClosedOnce);
        assertThat(status(running)).isEqualTo("SUSPENDED");
        assertThat(outbox(running)).isZero();
        assertThat(status(banned)).isEqualTo("BANNED");
        assertThat(count("SELECT count(*) FROM user_suspensions WHERE user_id = ? AND lifted_at IS NULL", banned)).isEqualTo(1);
    }

    @Test
    @DisplayName("FR-024a: a second sweep closes nothing and sends no second e-mail")
    void secondSweepIsIdempotent() {
        long expired = suspended(ago());

        assertThat(job.run()).isEqualTo(1);
        assertThat(job.run()).isZero();
        assertThat(job.finishExpired(expired)).isFalse();

        assertClosedOnce(expired);
    }

    @Test
    @DisplayName("R9: more expired suspensions than one batch are all closed in a single run")
    void sweepWorksThroughMoreThanOneBatch() {
        List<Long> expired = new ArrayList<>();
        for (int i = 0; i < 130; i++) {
            expired.add(suspended(ago()));
        }

        assertThat(job.run()).isEqualTo(130);

        assertThat(count("SELECT count(*) FROM user_suspensions WHERE lift_reason = 'EXPIRED' AND user_id = ANY (?)",
                (Object) expired.toArray(Long[]::new))).isEqualTo(130);
    }

    @Test
    @DisplayName("R9: two instances sweeping at once still send one e-mail and write one audit row per account")
    void concurrentSweepsCloseEachAccountOnce() throws Exception {
        List<Long> expired = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            expired.add(suspended(ago()));
        }
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            List<Future<Integer>> runs = new ArrayList<>();
            for (int i = 0; i < 2; i++) {
                runs.add(pool.submit(() -> {
                    start.await();
                    return job.run();
                }));
            }
            start.countDown();
            int total = 0;
            for (Future<Integer> run : runs) {
                total += run.get();
            }
            assertThat(total).as("each suspension is closed by exactly one of the two").isEqualTo(20);
        } finally {
            pool.shutdownNow();
        }

        expired.forEach(this::assertClosedOnce);
    }

    @Test
    @DisplayName("FR-013, R9: e-mail sign-in right after ends_at works without waiting for the job, one e-mail only")
    void signInAfterTheSuspensionEnded() throws Exception {
        String email = AuthTestSupport.uniqueEmail();
        long id = suspended(email, ago());

        MockHttpServletResponse response = login(email, PASSWORD);

        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(json.readTree(response.getContentAsString()).path("account").path("id").asLong()).isEqualTo(id);
        assertClosedOnce(id);
        assertThat(count("SELECT count(*) FROM user_sessions WHERE user_id = ?", id)).isEqualTo(1);
        assertThat(count("SELECT count(*) FROM users WHERE id = ? AND last_sign_in_at IS NOT NULL", id)).isEqualTo(1);

        assertThat(login(email, PASSWORD).getStatus()).isEqualTo(200);
        job.run();
        assertClosedOnce(id);
    }

    @Test
    @DisplayName("FR-013: a wrong password after ends_at is a plain 401 and does not reveal or change anything")
    void wrongPasswordAfterTheSuspensionEnded() throws Exception {
        String email = AuthTestSupport.uniqueEmail();
        long id = suspended(email, ago());

        MockHttpServletResponse response = login(email, "not-the-password1");

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(code(response)).isEqualTo("INVALID_CREDENTIALS");
        assertThat(status(id)).isEqualTo("SUSPENDED");
    }

    @Test
    @DisplayName("R1, Q24: the old bearer of an account whose suspension ended is accepted again (GET /auth/me is 200)")
    void oldBearerIsAcceptedAfterTheSuspensionEnded() throws Exception {
        long id = suspended(ago());
        SignedIn caller = withOpenSession(id);

        MockHttpServletResponse response = me(caller);

        assertThat(response.getStatus()).isEqualTo(200);
        assertClosedOnce(id);
        assertThat(me(caller).getStatus()).isEqualTo(200);
        assertClosedOnce(id);
    }

    @Test
    @DisplayName("R1: a bearer whose session the suspension revoked is 401 after the end, the account is ACTIVE and can sign in")
    void revokedSessionStaysRevokedAfterTheSuspensionEnded() throws Exception {
        String email = AuthTestSupport.uniqueEmail();
        long id = suspended(email, ago());
        long sessionId = support.session(id, Instant.now(), Instant.now().plus(30, ChronoUnit.DAYS), ago());
        SignedIn caller = new SignedIn(id, sessionId, support.jwt(id, sessionId));

        MockHttpServletResponse response = me(caller);

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(code(response)).isEqualTo("UNAUTHENTICATED");
        assertClosedOnce(id);
        assertThat(login(email, PASSWORD).getStatus()).isEqualTo(200);
    }

    @Test
    @DisplayName("011 FR-037a, Q24: POST /me/deletion after the suspension ended is 204")
    void deletionAfterTheSuspensionEnded() throws Exception {
        long id = suspended(ago());
        SignedIn caller = withOpenSession(id);
        support.reauthenticated(caller.sessionId(), Instant.now());

        MockHttpServletResponse response = deleteAccount(caller);

        assertThat(response.getStatus()).isEqualTo(204);
        assertThat(count("SELECT count(*) FROM users WHERE id = ?", id)).isZero();
    }

    @Test
    @DisplayName("FR-013: a running suspension still blocks sign-in, the bearer and the deletion with 403 and endsAt")
    void runningSuspensionStillBlocks() throws Exception {
        String email = AuthTestSupport.uniqueEmail();
        Instant endsAt = ahead();
        long id = suspended(email, endsAt);
        SignedIn caller = withOpenSession(id);
        support.reauthenticated(caller.sessionId(), Instant.now());

        for (MockHttpServletResponse response : List.of(login(email, PASSWORD), me(caller), deleteAccount(caller))) {
            assertThat(response.getStatus()).isEqualTo(403);
            JsonNode body = json.readTree(response.getContentAsString());
            assertThat(body.path("code").asText()).isEqualTo("ACCOUNT_SUSPENDED");
            assertThat(Instant.parse(body.path("endsAt").asText())).isEqualTo(endsAt);
        }
        job.run();

        assertThat(status(id)).isEqualTo("SUSPENDED");
        assertThat(outbox(id)).isZero();
        assertThat(count("SELECT count(*) FROM users WHERE id = ?", id)).isEqualTo(1);
    }

    @Test
    @DisplayName("FR-013: a ban is never lifted by time: sign-in, the bearer and the sweep leave it as it was")
    void banStillBlocks() throws Exception {
        String email = AuthTestSupport.uniqueEmail();
        long id = support.userWithPassword(email, PASSWORD, Role.MEMBER, AccountStatus.BANNED, true);
        support.sanction(id, "Fraud", null);
        SignedIn caller = withOpenSession(id);

        MockHttpServletResponse signIn = login(email, PASSWORD);
        MockHttpServletResponse bearer = me(caller);
        job.run();

        assertThat(signIn.getStatus()).isEqualTo(403);
        assertThat(code(signIn)).isEqualTo("ACCOUNT_BANNED");
        assertThat(bearer.getStatus()).isEqualTo(403);
        assertThat(code(bearer)).isEqualTo("ACCOUNT_BANNED");
        assertThat(status(id)).isEqualTo("BANNED");
        assertThat(count("SELECT count(*) FROM user_suspensions WHERE user_id = ? AND lifted_at IS NULL", id)).isEqualTo(1);
        assertThat(outbox(id)).isZero();
    }
}
