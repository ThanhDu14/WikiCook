package com.wikicook.auth.service;

import com.wikicook.auth.api.AccountGuard;
import com.wikicook.auth.job.SuspensionExpiryJob;
import com.wikicook.auth.repository.UserSuspensionRepository;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * {@link AccountGuard} (spec 010 FR-023, FR-026; 011 FR-037, FR-037a). It runs inside the deletion transaction of 011
 * ({@code MANDATORY}): the lock on the active Administrators has to last until that transaction ends, otherwise two
 * Administrators could delete themselves at once and leave none. The locks are taken in id order, as in
 * {@code AccountAdminService}, so they cannot deadlock with each other.
 *
 * <p>A suspension that has run out is closed first ({@link SuspensionExpiryJob#finishExpired}, its own short
 * transaction), because the job only runs every few minutes and 011 FR-037a lets the account leave once it ends.
 */
@Service
public class AccountGuardImpl implements AccountGuard {

    private final JdbcTemplate jdbc;
    private final SuspensionExpiryJob expiry;
    private final UserSuspensionRepository suspensions;

    public AccountGuardImpl(JdbcTemplate jdbc, SuspensionExpiryJob expiry, UserSuspensionRepository suspensions) {
        this.jdbc = jdbc;
        this.expiry = expiry;
        this.suspensions = suspensions;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void assertSelfDeletionAllowed(long userId) {
        expiry.finishExpired(userId);
        List<String[]> row = jdbc.query("SELECT role, status FROM users WHERE id = ?",
                (rs, n) -> new String[] {rs.getString(1), rs.getString(2)}, userId);
        if (row.isEmpty()) {
            throw AuthException.userNotFound();
        }
        String role = row.get(0)[0];
        String status = row.get(0)[1];

        if ("SUSPENDED".equals(status)) {
            suspensions.findRunning(userId).ifPresent(sanction -> {
                throw AuthException.accountSuspended(sanction.getReason(), sanction.getEndsAt());
            });
            throw AuthException.accountSuspended(null, null);
        }
        if ("ADMINISTRATOR".equals(role) && "ACTIVE".equals(status)) {
            List<Long> administrators = jdbc.queryForList(
                    "SELECT id FROM users WHERE role = 'ADMINISTRATOR' AND status = 'ACTIVE' ORDER BY id FOR UPDATE",
                    Long.class);
            if (administrators.size() == 1 && administrators.contains(userId)) {
                throw AuthException.lastAdministrator();
            }
        }
    }
}
