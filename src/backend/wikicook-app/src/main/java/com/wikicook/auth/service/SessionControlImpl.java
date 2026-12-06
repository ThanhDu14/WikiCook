package com.wikicook.auth.service;

import com.wikicook.auth.api.SessionControl;
import java.sql.Timestamp;
import java.time.Clock;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** {@link SessionControl}: ends sessions in the transaction of the caller (011 FR-028). */
@Service
public class SessionControlImpl implements SessionControl {

    private final JdbcTemplate jdbc;
    private final Clock clock;

    public SessionControlImpl(JdbcTemplate jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void revokeAllExcept(long userId, long keepSessionId) {
        jdbc.update("UPDATE user_sessions SET revoked_at = ? WHERE user_id = ? AND id <> ? AND revoked_at IS NULL",
                Timestamp.from(clock.instant()), userId, keepSessionId);
    }

    @Override
    @Transactional
    public void revokeAll(long userId) {
        jdbc.update("UPDATE user_sessions SET revoked_at = ? WHERE user_id = ? AND revoked_at IS NULL",
                Timestamp.from(clock.instant()), userId);
    }
}
