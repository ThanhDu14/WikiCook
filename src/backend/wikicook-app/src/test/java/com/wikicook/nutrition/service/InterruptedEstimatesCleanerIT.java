package com.wikicook.nutrition.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.ai.quota.AiFeature;
import com.wikicook.ai.quota.AiOutcome;
import com.wikicook.ai.quota.AiQuotaService;
import com.wikicook.ai.quota.AiTrigger;
import com.wikicook.nutrition.NutritionSeed;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.domain.NutritionStatus;
import com.wikicook.nutrition.domain.RecipeNutrition;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.support.AbstractPostgresIT;
import java.util.List;
import java.util.Map;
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
    NutritionAudit audit;

    @Autowired
    AiQuotaService quota;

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
        int attemptsBefore = jdbc.queryForObject("SELECT count(*) FROM ai_requests WHERE called_llm", Integer.class);

        cleaner.cleanUp();

        RecipeNutrition interrupted = rows.findById(a).orElseThrow();
        assertThat(interrupted.status()).isEqualTo(NutritionStatus.FAILED);
        assertThat(interrupted.lastError()).isEqualTo(FailureReason.INTERRUPTED);
        assertThat(rows.findById(b).orElseThrow().lastError()).as("other rows untouched")
                .isEqualTo(FailureReason.AI_ERROR);
        assertThat(queue.pending()).as("nothing re-queued").isEmpty();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM ai_requests WHERE called_llm", Integer.class))
                .isEqualTo(attemptsBefore);
    }

    private List<Map<String, Object>> attempts(long recipeId) {
        return jdbc.queryForList("SELECT trigger, outcome, reason, called_llm, actor_id FROM ai_requests "
                + "WHERE recipe_id = ? ORDER BY id", recipeId);
    }

    @Test
    void anAttemptCutShortSaysItWasInterrupted() { // F4: the placeholder FAILED row had no reason
        NutritionSeed seed = new NutritionSeed(jdbc);
        long recipe = seed.recipeA();
        quota.reserveForRecipe(AiFeature.NUTRITION, AiTrigger.APPROVAL, recipe, null);

        cleaner.cleanUp();

        assertThat(attempts(recipe)).singleElement().satisfies(row ->
                assertThat(row).containsEntry("outcome", "FAILED").containsEntry("reason", "INTERRUPTED"));
    }

    @Test
    void aRecalculationLostInTheQueueIsRecordedOnceWithoutAnAiCall() { // F4: it vanished without a trace
        NutritionSeed seed = new NutritionSeed(jdbc);
        long recipe = seed.recipeA();
        long admin = seed.admin();
        audit.recalcRequested(admin, recipe);

        cleaner.cleanUp();
        cleaner.cleanUp();

        assertThat(attempts(recipe)).singleElement().satisfies(row -> assertThat(row)
                .containsEntry("trigger", "ADMIN_RECALC").containsEntry("outcome", "FAILED")
                .containsEntry("reason", "INTERRUPTED").containsEntry("called_llm", false)
                .containsEntry("actor_id", admin));
    }

    @Test
    void aFinishedRecalculationIsLeftAlone() {
        NutritionSeed seed = new NutritionSeed(jdbc);
        long recipe = seed.recipeA();
        long admin = seed.admin();
        audit.recalcRequested(admin, recipe);
        long row = quota.reserveForRecipe(AiFeature.NUTRITION, AiTrigger.ADMIN_RECALC, recipe, admin).requestRowId();
        quota.finish(row, AiOutcome.SUCCESS, true, null, null);

        cleaner.cleanUp();

        assertThat(attempts(recipe)).singleElement().satisfies(r ->
                assertThat(r).containsEntry("outcome", "SUCCESS").containsEntry("reason", null));
    }
}
