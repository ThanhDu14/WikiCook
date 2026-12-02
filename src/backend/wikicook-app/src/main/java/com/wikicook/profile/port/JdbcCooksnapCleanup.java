package com.wikicook.profile.port;

import com.wikicook.review.service.StorageService;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * The stand-in for the review module (spec 070 has the tables, {@code V501}, but no cleanup for account deletion): deletes the
 * rows and asks {@link StorageService} to delete each file after the commit, so a rollback keeps the pictures. Spec 070 may
 * replace it with its own {@link CooksnapCleanupPort}.
 */
public class JdbcCooksnapCleanup implements CooksnapCleanupPort {

    private final JdbcTemplate jdbc;
    private final StorageService files;

    public JdbcCooksnapCleanup(JdbcTemplate jdbc, StorageService files) {
        this.jdbc = jdbc;
        this.files = files;
    }

    @Override
    public void deleteAll(long userId) {
        List<String> keys = jdbc.queryForList("SELECT storage_key FROM cooksnaps WHERE user_id = ?", String.class, userId);
        jdbc.update("DELETE FROM cooksnaps WHERE user_id = ?", userId);
        keys.forEach(files::registerPostCommitDeletion);
    }
}
