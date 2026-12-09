package com.wikicook.review.job;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.common.media.MediaStorage;
import com.wikicook.review.repository.CooksnapFilesPendingRepository;
import com.wikicook.review.repository.CooksnapFilesPendingRepository.Move;
import com.wikicook.support.AbstractPostgresIT;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/** The files_pending ledger (V504) on the real schema, and the job that retries a Cooksnap hide (070 FR-008). */
@SpringBootTest
class CooksnapFileSyncJobIT extends AbstractPostgresIT {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private CooksnapFilesPendingRepository pending;

    @Autowired
    private CooksnapFileSyncJob job;

    @Autowired
    private MediaStorage storage;

    private String storageKey;

    @BeforeEach
    void setUp() {
        jdbc.update("UPDATE cooksnaps SET files_pending = NULL");
        String tag = UUID.randomUUID().toString().substring(0, 8);
        Long userId = jdbc.queryForObject(
                "INSERT INTO users (email, display_name) VALUES (?, 'Sync') RETURNING id",
                Long.class, "sync-" + tag + "@example.com");
        Long recipeId = jdbc.queryForObject(
                "INSERT INTO recipes (author_id, title) VALUES (?, 'Món thử đồng bộ') RETURNING id", Long.class, userId);
        Long reviewId = jdbc.queryForObject(
                "INSERT INTO reviews (recipe_id, user_id, rating) VALUES (?, ?, 5) RETURNING id",
                Long.class, recipeId, userId);
        storageKey = "cs_" + recipeId + "_sync_" + tag + ".webp";
        jdbc.update("""
                INSERT INTO cooksnaps (recipe_id, review_id, user_id, storage_key, content_type, size_bytes, status)
                VALUES (?, ?, ?, ?, 'image/webp', 10, 'HIDDEN')
                """, recipeId, reviewId, userId, storageKey);
    }

    @Test
    @DisplayName("A hide left pending by a failed move is retried: the files leave the public path and the mark clears")
    void retriesPendingHide() {
        storage.store("cooksnaps/" + storageKey, new byte[] {1, 2});
        storage.store("cooksnaps/thumb_" + storageKey, new byte[] {3});
        pending.mark(storageKey, Move.HIDE);

        assertThat(job.run()).isEqualTo(1);

        assertThat(storage.load("cooksnaps/" + storageKey)).isEmpty();
        assertThat(storage.load("cooksnaps/thumb_" + storageKey)).isEmpty();
        assertThat(storage.load("hidden/cooksnaps/" + storageKey)).isPresent();
        assertThat(filesPending()).isNull();
        assertThat(job.run()).isZero();

        storage.delete("hidden/cooksnaps/" + storageKey);
        storage.delete("hidden/cooksnaps/thumb_" + storageKey);
    }

    @Test
    @DisplayName("A restore recorded after the hide wins: clearing the older hide leaves the restore pending")
    void laterMoveWins() {
        pending.mark(storageKey, Move.HIDE);
        pending.mark(storageKey, Move.RESTORE);

        pending.clear(storageKey, Move.HIDE);

        assertThat(filesPending()).isEqualTo("RESTORE");
        assertThat(pending.findPending(10)).extracting(p -> p.storageKey()).contains(storageKey);
    }

    private String filesPending() {
        return jdbc.queryForObject("SELECT files_pending FROM cooksnaps WHERE storage_key = ?", String.class,
                storageKey);
    }
}
