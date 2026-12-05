package com.wikicook.auth.job;

import com.wikicook.auth.api.AuditWriter;
import com.wikicook.auth.config.AuthProperties;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Closes suspensions whose end date has passed (FR-024a, research R9): {@code lifted_at = ends_at}, {@code lift_reason =
 * EXPIRED}, the account goes back to ACTIVE, one {@code SUSPENSION_ENDED} email is queued and the end is audited.
 *
 * <p>{@link #finishExpired(long)} is the part every caller needs: the sweep runs only every five minutes, so whatever
 * reads the status of an account first closes an ended suspension itself: {@code AccountAdminService}, e-mail and
 * Google sign-in, the check of a bearer ({@code SessionJwtAuthenticationConverter}) and the deletion guard of 011. It
 * runs in its <em>own</em> transaction (a {@code REQUIRES_NEW} {@link TransactionTemplate}, so it also works when called
 * from {@link #run()} of this class) that commits at once: if it shared the caller's transaction, a refused operation
 * (for example lifting a suspension that already ended, a 409) would roll the ending back and lose the email. It is
 * idempotent ({@code UPDATE … WHERE lifted_at IS NULL}; a concurrent caller waits for the row lock and then finds
 * nothing to do), so the email is queued only once even when several instances sweep at the same time.
 *
 * <p>{@link #run()} is the sweep: it takes the due suspensions in batches and closes each account in its own short
 * transaction, so one failing account does not hold back the others. The {@code @Scheduled} method runs it only when
 * {@code wikicook.auth.jobs.enabled} is true (tests call {@code run()} directly).
 */
@Component
public class SuspensionExpiryJob {

    /** Audit action of a suspension that ended by itself; {@code ACCOUNT_REINSTATED} is reserved for an early lift. */
    public static final String AUDIT_ACTION = "SUSPENSION_EXPIRED";

    private static final Logger log = LoggerFactory.getLogger(SuspensionExpiryJob.class);
    private static final int BATCH_SIZE = 100;

    private final JdbcTemplate jdbc;
    private final Clock clock;
    private final AuditWriter audit;
    private final AuthProperties properties;
    private final TransactionTemplate ownTransaction;

    public SuspensionExpiryJob(JdbcTemplate jdbc, Clock clock, AuditWriter audit, AuthProperties properties,
            PlatformTransactionManager transactionManager) {
        this.jdbc = jdbc;
        this.clock = clock;
        this.audit = audit;
        this.properties = properties;
        this.ownTransaction = new TransactionTemplate(transactionManager);
        this.ownTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Scheduled(cron = "0 */5 * * * *", zone = "Asia/Ho_Chi_Minh")
    public void scheduled() {
        if (properties.jobs().enabled()) {
            run();
        }
    }

    /** @return how many suspensions this run closed (those another instance closed first are not counted) */
    public int run() {
        int closed = 0;
        while (true) {
            List<Long> due = jdbc.queryForList("""
                    SELECT user_id FROM user_suspensions
                    WHERE kind = 'SUSPENSION' AND lifted_at IS NULL AND ends_at <= ?
                    ORDER BY ends_at LIMIT ?
                    """, Long.class, Timestamp.from(clock.instant()), BATCH_SIZE);
            int closedInBatch = 0;
            for (long userId : due) {
                try {
                    if (finishExpired(userId)) {
                        closedInBatch++;
                    }
                } catch (RuntimeException e) {
                    log.warn("Could not close the expired suspension of user {}", userId, e);
                }
            }
            closed += closedInBatch;
            // a short batch is the last one; a batch that closed nothing (all failed, or another instance was faster)
            // ends the run so it cannot loop on the same rows, the next run takes what is left
            if (due.size() < BATCH_SIZE || closedInBatch == 0) {
                return closed;
            }
        }
    }

    /** @return true when a suspension of this user was closed now */
    public boolean finishExpired(long userId) {
        return Boolean.TRUE.equals(ownTransaction.execute(status -> close(userId)));
    }

    private boolean close(long userId) {
        Instant now = clock.instant();
        List<Timestamp> ended = jdbc.queryForList("""
                UPDATE user_suspensions SET lifted_at = ends_at, lift_reason = 'EXPIRED'
                WHERE user_id = ? AND kind = 'SUSPENSION' AND lifted_at IS NULL AND ends_at <= ?
                RETURNING ends_at
                """, Timestamp.class, userId, Timestamp.from(now));
        if (ended.isEmpty()) {
            return false;
        }
        jdbc.update("UPDATE users SET status = 'ACTIVE', updated_at = ? WHERE id = ? AND status = 'SUSPENDED'",
                Timestamp.from(now), userId);
        jdbc.update("""
                INSERT INTO email_outbox (user_id, template, payload, next_attempt_at, created_at)
                VALUES (?, 'SUSPENSION_ENDED', jsonb_build_object('endedAt', ?::text), ?, ?)
                """, userId, ended.get(0).toInstant().toString(), Timestamp.from(now), Timestamp.from(now));
        audit.write(AUDIT_ACTION, null, "USER", userId, Map.of("endedAt", ended.get(0).toInstant().toString()));
        return true;
    }
}
