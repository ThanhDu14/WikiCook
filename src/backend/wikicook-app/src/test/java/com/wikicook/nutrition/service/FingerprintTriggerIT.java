package com.wikicook.nutrition.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.ai.quota.AiTrigger;
import com.wikicook.common.event.RecipePublishedEvent;
import com.wikicook.common.event.RecipeRevisionApprovedEvent;
import com.wikicook.nutrition.NutritionSeed;
import com.wikicook.nutrition.domain.DietLabel;
import com.wikicook.nutrition.domain.EstimateValues;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.domain.NutritionStatus;
import com.wikicook.nutrition.domain.RecipeNutrition;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.support.AbstractPostgresIT;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * T050: an approved revision recomputes only when the fingerprint changed (US5-1, US5-2, FR-008), and a republished
 * recipe with the same input keeps its estimate, even a failed one (US5-4, FR-006). The worker is off so the queue can
 * be inspected.
 */
@SpringBootTest(properties = "wikicook.ai.nutrition.worker-enabled=false")
class FingerprintTriggerIT extends AbstractPostgresIT {

    @Autowired
    ApplicationEventPublisher events;

    @Autowired
    TransactionTemplate transaction;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    RecipeNutritionRepository rows;

    @Autowired
    EstimationInputBuilder inputs;

    @Autowired
    NutritionQueue queue;

    private NutritionSeed seed;

    @BeforeEach
    void setUp() {
        queue.clear();
        seed = new NutritionSeed(jdbc);
    }

    @AfterEach
    void tearDown() {
        queue.clear();
    }

    private void publish(Object event) {
        transaction.executeWithoutResult(status -> events.publishEvent(event));
    }

    private String fingerprintOf(long recipeId) {
        return inputs.build(recipeId).orElseThrow().fingerprint();
    }

    /** Recipe A with a stored, hidden estimate for its current input. */
    private long estimatedRecipe() {
        long a = seed.recipeA();
        String fp = fingerprintOf(a);
        rows.upsertCalculating(a, fp);
        rows.writeResultIfFingerprint(a, fp,
                new EstimateValues(520, 30, 60, 15, List.of(DietLabel.DAIRY_FREE), false, "{}"), Instant.now());
        jdbc.update("UPDATE recipe_nutrition SET is_hidden = true, hidden_reason = 'test' WHERE recipe_id = ?", a);
        return a;
    }

    private long aiRequestCountOf(long recipeId) {
        return jdbc.queryForObject("SELECT count(*) FROM ai_requests WHERE recipe_id = ?", Long.class, recipeId);
    }

    @Test
    void revisionChangingQuantitiesResetsTheEstimateAndQueuesOneRevisionTask() { // US5-1
        long a = estimatedRecipe();
        jdbc.update("UPDATE recipe_ingredients SET quantity = 500 WHERE recipe_id = ? AND position = 1", a);

        publish(new RecipeRevisionApprovedEvent(a, true));

        RecipeNutrition row = rows.findById(a).orElseThrow();
        assertThat(row.status()).isEqualTo(NutritionStatus.CALCULATING);
        assertThat(row.inputFingerprint()).isEqualTo(fingerprintOf(a));
        assertThat(row.kcal()).isNull();
        assertThat(row.dietLabels()).isEmpty();
        assertThat(row.hidden()).isTrue();
        assertThat(queue.pending()).singleElement().satisfies(task -> {
            assertThat(task.recipeId()).isEqualTo(a);
            assertThat(task.trigger()).isEqualTo(AiTrigger.REVISION);
        });
    }

    @Test
    void revisionWithoutIngredientOrServingChangeKeepsTheEstimate() { // US5-2, FR-008
        long a = estimatedRecipe();

        publish(new RecipeRevisionApprovedEvent(a, false));

        assertThat(rows.findById(a).orElseThrow().status()).isEqualTo(NutritionStatus.AVAILABLE);
        assertThat(queue.pending()).isEmpty();
        assertThat(aiRequestCountOf(a)).isZero();
    }

    @Test
    void revisionFlaggedButWithTheSameFingerprintKeepsTheEstimate() { // US5-2: e.g. a line moved and moved back
        long a = estimatedRecipe();

        publish(new RecipeRevisionApprovedEvent(a, true));

        RecipeNutrition row = rows.findById(a).orElseThrow();
        assertThat(row.status()).isEqualTo(NutritionStatus.AVAILABLE);
        assertThat(row.kcal()).isEqualTo(520);
        assertThat(queue.pending()).isEmpty();
    }

    @Test
    void republishingTheSameInputReusesTheEstimateEvenWhenItFailed() { // US5-4, FR-006
        long a = seed.recipeA();
        String fp = fingerprintOf(a);
        rows.upsertCalculating(a, fp);
        rows.markFailedIfFingerprint(a, fp, FailureReason.AI_ERROR);
        jdbc.update("UPDATE recipes SET status = 'ARCHIVED' WHERE id = ?", a);
        jdbc.update("UPDATE recipes SET status = 'PUBLISHED' WHERE id = ?", a);

        publish(new RecipePublishedEvent(a));

        RecipeNutrition row = rows.findById(a).orElseThrow();
        assertThat(row.status()).isEqualTo(NutritionStatus.FAILED);
        assertThat(row.lastError()).isEqualTo(FailureReason.AI_ERROR);
        assertThat(queue.pending()).isEmpty();
    }
}
