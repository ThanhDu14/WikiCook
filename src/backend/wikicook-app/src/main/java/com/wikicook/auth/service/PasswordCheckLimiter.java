package com.wikicook.auth.service;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * The counter of wrong passwords while signed in (spec 010 FR-022b, research R17): {@code password_check_failures},
 * one row per try that is not proven right yet. Like {@link SignInThrottle} it never holds a transaction while the
 * password is compared:
 *
 * <ol>
 * <li>{@link #admit}: a short transaction under {@code pg_advisory_xact_lock} of the user refuses the try when the five
 *     newest rows are less than 15 minutes apart and 15 minutes have not passed since the newest, otherwise stores the
 *     try <em>before</em> the comparison and commits. Parallel tries queue on the lock, so together they cannot compare
 *     more than five passwords. A refused try is not stored and cannot extend the wait;
 * <li>the caller compares (BCrypt, no transaction);
 * <li>{@link #cleared} after the right password removes every row ("in a row", as FR-012); a wrong one leaves its row.
 * </ol>
 *
 * <p>Both steps run in their own transaction, so a failure rolled back by the caller still costs a try. Time comes from
 * the shared {@link Clock}.
 */
@Component
public class PasswordCheckLimiter {

    public static final int MAX_FAILURES = 5;
    public static final Duration WINDOW = Duration.ofMinutes(15);
    public static final Duration LOCK = Duration.ofMinutes(15);

    private final JdbcTemplate jdbc;
    private final Clock clock;

    public PasswordCheckLimiter(JdbcTemplate jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    /** @throws AuthException 429 {@code PASSWORD_CHECK_LIMITED} with {@code retryAfterSeconds}; nothing is stored then */
    @Transactional(propagation = Propagation.REQUIRES_NEW, noRollbackFor = AuthException.class)
    public void admit(long userId) {
        Instant now = clock.instant();
        jdbc.query("SELECT pg_advisory_xact_lock(hashtextextended(?, 1))", rs -> null, "password-check:" + userId);
        List<Timestamp> newest = jdbc.queryForList(
                "SELECT created_at FROM password_check_failures WHERE user_id = ? ORDER BY id DESC LIMIT ?", Timestamp.class,
                userId, MAX_FAILURES);
        if (newest.size() == MAX_FAILURES) {
            Instant last = newest.get(0).toInstant();
            Instant first = newest.get(MAX_FAILURES - 1).toInstant();
            Instant until = last.plus(LOCK);
            // five wrong ones spread over 15 minutes or more are not "within 15 minutes"
            if (Duration.between(first, last).compareTo(WINDOW) < 0 && now.isBefore(until)) {
                long seconds = Math.max(1, (Duration.between(now, until).toMillis() + 999) / 1000);
                throw new AuthException(AuthErrorCode.PASSWORD_CHECK_LIMITED, "Too many wrong passwords, try again later")
                        .with("retryAfterSeconds", seconds);
            }
        }
        jdbc.update("INSERT INTO password_check_failures (user_id, created_at) VALUES (?, ?)", userId, Timestamp.from(now));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void cleared(long userId) {
        jdbc.update("DELETE FROM password_check_failures WHERE user_id = ?", userId);
    }
}
