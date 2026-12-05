package com.wikicook.auth.service;

import com.wikicook.auth.api.PasswordService;
import com.wikicook.auth.api.ReauthService;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/**
 * {@link ReauthService} on {@code user_sessions.reauthenticated_at}. The stamp belongs to one session: proving the
 * password in one browser does not open the others. The password is checked by {@link PasswordService#checkCurrent}: the
 * comparison goes through the BCrypt bulkhead with no transaction held, and a wrong password is counted together with
 * the wrong ones of the password change of 011, five in 15 minutes closing both for 15 minutes (FR-022b, research R17).
 */
@Service
public class ReauthServiceImpl implements ReauthService {

    private final JdbcTemplate jdbc;
    private final Clock clock;
    private final PasswordService passwords;

    public ReauthServiceImpl(JdbcTemplate jdbc, Clock clock, PasswordService passwords) {
        this.jdbc = jdbc;
        this.clock = clock;
        this.passwords = passwords;
    }

    @Override
    public void requireRecent(long sessionId, Duration maxAge) {
        if (!isRecent(sessionId, maxAge)) {
            throw AuthException.reauthRequired();
        }
    }

    @Override
    public boolean isRecent(long sessionId, Duration maxAge) {
        Timestamp stamp = jdbc.query("SELECT reauthenticated_at FROM user_sessions WHERE id = ?",
                rs -> rs.next() ? rs.getTimestamp(1) : null, sessionId);
        if (stamp == null) {
            return false;
        }
        Instant limit = stamp.toInstant().plus(maxAge);
        return !clock.instant().isAfter(limit);
    }

    /** @throws AuthException 401 {@code INVALID_CREDENTIALS} for a wrong password; 429 {@code PASSWORD_CHECK_LIMITED} */
    @Override
    public void reauthenticate(long userId, long sessionId, String password) {
        if (!passwords.checkCurrent(userId, password)) {
            throw AuthException.invalidCredentials();
        }
        jdbc.update("UPDATE user_sessions SET reauthenticated_at = ? WHERE id = ?", Timestamp.from(clock.instant()),
                sessionId);
    }
}
