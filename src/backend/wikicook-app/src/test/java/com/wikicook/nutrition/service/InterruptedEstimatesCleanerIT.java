package com.wikicook.nutrition.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.nutrition.NutritionSeed;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.domain.NutritionStatus;
import com.wikicook.nutrition.domain.RecipeNutrition;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.support.AbstractPostgresIT;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/** T032: work lost with the previous process is failed on start-up, never retried (research R4, FR-006, N19). */
@SpringBootTest(properties = "wikicook.ai.nutrition.worker-enabled=false")
class InterruptedEstimatesCleanerIT extends AbstractPostgresIT {

    @Autowired
    InterruptedEstimatesCleaner cleaner;

    @Autowired
    NutritionQueue queue;

    @Autowired
    RecipeNutritionRepository rows;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void calculatingRowsBecomeInterruptedWithoutAnyAiCall() {
        NutritionSeed seed = new NutritionSeed(jdbc);
        long a = seed.recipeA();
        long b = seed.recipeB();
        rows.upsertCalculating(a, "1".repeat(64));
        rows.upsertCalculating(b, "2".repeat(64));
        rows.markFailedIfFingerprint(b, "2".repeat(64), FailureReason.AI_ERROR);
        queue.clear();
        int attemptsBefore = jdbc.queryForObject("SELECT count(*) FROM ai_requests", Integer.class);

        cleaner.cleanUp();

        RecipeNutrition interrupted = rows.findById(a).orElseThrow();
        assertThat(interrupted.status()).isEqualTo(NutritionStatus.FAILED);
        assertThat(interrupted.lastError()).isEqualTo(FailureReason.INTERRUPTED);
        assertThat(rows.findById(b).orElseThrow().lastError()).as("other rows untouched")
                .isEqualTo(FailureReason.AI_ERROR);
        assertThat(queue.pending()).as("nothing re-queued").isEmpty();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM ai_requests", Integer.class)).isEqualTo(attemptsBefore);
    }
}
