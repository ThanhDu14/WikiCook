package com.wikicook.profile.repository;

import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * The credential columns of {@code users} that "change password" and "set password" read and write (spec 011 R10). Plain
 * SQL on purpose: the two updates are conditional on the hash that was checked, which is what makes two clicks at once
 * end with one winner without holding a lock while BCrypt runs. Entity {@code UserAccount} of spec 010 owns the rest.
 */
@Repository
public class UserCredentialRepository {

    /** {@code passwordHash} is null for an account that signs in only with Google. */
    public record Credentials(String email, String passwordHash) {
    }

    private final JdbcTemplate jdbc;

    public UserCredentialRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Credentials> find(long userId) {
        return jdbc.query("SELECT email, password_hash FROM users WHERE id = ?",
                (rs, n) -> new Credentials(rs.getString(1), rs.getString(2)), userId).stream().findFirst();
    }

    /** @return false when the hash is no longer {@code oldHash}: another request changed the password first */
    public boolean replaceHash(long userId, String oldHash, String newHash) {
        return jdbc.update("UPDATE users SET password_hash = ?, updated_at = now() WHERE id = ? AND password_hash = ?", newHash,
                userId, oldHash) == 1;
    }

    /** @return false when the account has a password by now */
    public boolean setInitialHash(long userId, String newHash) {
        return jdbc.update("UPDATE users SET password_hash = ?, updated_at = now() WHERE id = ? AND password_hash IS NULL",
                newHash, userId) == 1;
    }
}
