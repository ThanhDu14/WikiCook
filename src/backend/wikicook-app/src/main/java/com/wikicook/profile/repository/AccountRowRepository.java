package com.wikicook.profile.repository;

import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * The row of {@code users} that account deletion locks and removes (spec 011 R11, steps 3 and 7). The lock is
 * {@code FOR UPDATE}, taken after the guard of spec 010 has locked the Administrators, in that order (R11, 010 R10).
 */
@Repository
public class AccountRowRepository {

    /** {@code status} is {@code ACTIVE}, {@code SUSPENDED} or {@code BANNED}; the email is the normalized one. */
    public record AccountRow(String email, String status, String avatarStorageKey) {
    }

    private final JdbcTemplate jdbc;

    public AccountRowRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<AccountRow> lockById(long userId) {
        return jdbc.query("SELECT email, status, avatar_storage_key FROM users WHERE id = ? FOR UPDATE",
                (rs, n) -> new AccountRow(rs.getString(1), rs.getString(2), rs.getString(3)), userId).stream().findFirst();
    }

    /** Everything that references the user either goes with it ({@code CASCADE}) or loses the link ({@code SET NULL}). */
    public void delete(long userId) {
        jdbc.update("DELETE FROM users WHERE id = ?", userId);
    }
}
