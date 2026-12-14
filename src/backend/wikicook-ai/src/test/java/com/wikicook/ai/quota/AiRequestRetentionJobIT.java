package com.wikicook.ai.quota;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.ai.db.AbstractPostgresIT;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * T070: nutrition attempts are kept at least 30 days and then removed (NFR-009, research R16). The job only deletes
 * log rows: it never asks the AI. Meal planner rows are left to the embedding reconcile job of 031 (90 days, T085).
 */
class AiRequestRetentionJobIT extends AbstractPostgresIT {

    private static final Instant NOW = Instant.parse("2026-12-13T21:00:00Z"); // 04:00 in Hồ Chí Minh City

    private final AiRequestRetentionJob job = new AiRequestRetentionJob(new AiRequestRepository(namedJdbc),
            Clock.fixed(NOW, ZoneOffset.UTC));
    private long userId;
    private long recipeId;

    @BeforeEach
    void seed() {
        jdbc.update("DELETE FROM ai_requests");
        userId = insertUser("retention-" + UUID.randomUUID() + "@wikicook.test");
        recipeId = insertRecipe();
    }

    private void insert(String feature, String trigger, Duration age) {
        jdbc.update("""
                INSERT INTO ai_requests (feature, trigger, outcome, called_llm, counted, user_id, recipe_id, week_start,
                                         created_at)
                VALUES (?, ?, 'SUCCESS', true, false, ?, ?, DATE '2026-11-02', ?)
                """, feature, trigger, "MEAL_PLANNER".equals(feature) ? userId : null, recipeId,
                Timestamp.from(NOW.minus(age)));
    }

    private long count(String feature) {
        Long n = jdbc.queryForObject("SELECT count(*) FROM ai_requests WHERE feature = ?", Long.class, feature);
        return n == null ? 0 : n;
    }

    @Test
    void removesNutritionRowsOlderThan30DaysAndKeepsTheRest() {
        insert("NUTRITION", "APPROVAL", Duration.ofDays(31));
        insert("NUTRITION", "ADMIN_RECALC", Duration.ofDays(30).plusMinutes(1));
        insert("NUTRITION", "REVISION", Duration.ofDays(29));
        insert("NUTRITION", "IMPORT", Duration.ofDays(1));
        insert("MEAL_PLANNER", "USER", Duration.ofDays(200));

        int deleted = job.purge();

        assertThat(deleted).isEqualTo(2);
        assertThat(count("NUTRITION")).isEqualTo(2);
        assertThat(count("MEAL_PLANNER")).isEqualTo(1); // not this job's rows
    }

    @Test
    void anEmptyTableIsFine() {
        assertThat(job.purge()).isZero();
    }
}
