package com.wikicook.nutrition.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.wikicook.ai.testing.FakeLlmClient;
import com.wikicook.nutrition.NutritionSeed;
import com.wikicook.nutrition.domain.EstimateValues;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.domain.NutritionStatus;
import com.wikicook.nutrition.domain.RecipeNutrition;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.support.AbstractPostgresIT;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * T062: an administrator's recalculation is the only way to ask the AI again (FR-006, FR-024). The figures on show
 * stay until a valid result replaces them, a bad result keeps them (research R10), and a hidden estimate stays hidden
 * (FR-025).
 */
@SpringBootTest(properties = {
        "wikicook.ai.llm.timeout=5s",
        "wikicook.ai.nutrition.min-interval=0s"})
@Import(AdminRecalculateFlowIT.FakeLlm.class)
class AdminRecalculateFlowIT extends AbstractPostgresIT {

    private static final Duration WAIT = Duration.ofSeconds(20);
    /** 4 servings: 600 kcal, 30 P, 75 C, 15 F per serving. */
    private static final String NEWER = "{\"kcal\": 2400, \"protein_g\": 120, \"carbs_g\": 300, \"fat_g\": 60,"
            + " \"diet_labels\": []}";

    @TestConfiguration
    static class FakeLlm {
        @Bean
        @Primary
        FakeLlmClient fakeLlmClient() {
            return new FakeLlmClient();
        }
    }

    @Autowired
    FakeLlmClient llm;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    RecipeNutritionRepository rows;

    @Autowired
    EstimationInputBuilder inputs;

    @Autowired
    NutritionQueue queue;

    @Autowired
    NutritionAdminService admin;

    @Autowired
    TransactionTemplate transaction;

    private NutritionSeed seed;
    private long actor;

    @BeforeEach
    void setUp() {
        jdbc.update("DELETE FROM ai_requests WHERE feature = 'NUTRITION'");
        seed = new NutritionSeed(jdbc);
        actor = seed.admin();
    }

    private long withEstimate(int kcal) {
        long a = seed.recipeA();
        String fp = inputs.build(a).orElseThrow().fingerprint();
        rows.upsertCalculating(a, fp);
        rows.writeResultIfFingerprint(a, fp, new EstimateValues(kcal, 20, 40, 10, List.of(), false, "{}"),
                Instant.now());
        return a;
    }

    private void awaitDone(long recipeId) {
        await().atMost(WAIT).until(() -> !queue.isQueued(recipeId));
    }

    private List<Map<String, Object>> attempts(long recipeId) {
        return jdbc.queryForList("SELECT trigger, outcome, reason, actor_id FROM ai_requests WHERE recipe_id = ?"
                + " ORDER BY id", recipeId);
    }

    @Test
    void oldFiguresStayUntilTheNewResultReplacesThem() { // US7-2
        long a = withEstimate(450);
        llm.thenSleep(Duration.ofMillis(800), NEWER);
        int callsBefore = llm.requests().size();

        admin.recalculate(a, actor);
        await().atMost(WAIT).until(() -> llm.requests().size() == callsBefore + 1);
        RecipeNutrition during = rows.findById(a).orElseThrow();
        assertThat(during.status()).isEqualTo(NutritionStatus.AVAILABLE);
        assertThat(during.kcal()).isEqualTo(450);

        awaitDone(a);
        assertThat(rows.findById(a).orElseThrow().kcal()).isEqualTo(600);
        assertThat(attempts(a)).singleElement().satisfies(attempt -> {
            assertThat(attempt.get("trigger")).isEqualTo("ADMIN_RECALC");
            assertThat(attempt.get("outcome")).isEqualTo("SUCCESS");
            assertThat(((Number) attempt.get("actor_id")).longValue()).isEqualTo(actor);
        });
    }

    @Test
    void aBadResultKeepsTheOldFigures() { // US7-3, N22
        long a = withEstimate(450);
        llm.thenReply("not json at all");

        admin.recalculate(a, actor);
        awaitDone(a);

        RecipeNutrition row = rows.findById(a).orElseThrow();
        assertThat(row.status()).isEqualTo(NutritionStatus.AVAILABLE);
        assertThat(row.kcal()).isEqualTo(450);
        assertThat(attempts(a)).singleElement().satisfies(attempt -> {
            assertThat(attempt.get("outcome")).isEqualTo("REJECTED");
            assertThat(attempt.get("reason")).isEqualTo("MALFORMED");
            assertThat(((Number) attempt.get("actor_id")).longValue()).isEqualTo(actor);
        });
    }

    @Test
    void aHiddenEstimateStaysHiddenAfterARecalculation() { // FR-025, N24
        long a = withEstimate(450);
        admin.hide(a, actor, "Số liệu nghi sai");
        llm.thenReply(NEWER);

        admin.recalculate(a, actor);
        awaitDone(a);

        RecipeNutrition row = rows.findById(a).orElseThrow();
        assertThat(row.kcal()).isEqualTo(600);
        assertThat(row.hidden()).isTrue();
    }

    @Test
    void theWorkIsQueuedOnlyAfterTheRecalculationCommitted() { // review of PR #143: fast worker vs commit
        long a = seed.recipeA(); // no estimate yet: recalculate inserts the CALCULATING row
        llm.thenReply(NEWER);
        int callsBefore = llm.requests().size();

        transaction.executeWithoutResult(status -> {
            admin.recalculate(a, actor);
            // Uncommitted: a worker must not be able to see the task, or it would update a row it cannot see yet.
            assertThat(queue.isQueued(a)).isFalse();
            assertThat(llm.requests()).hasSize(callsBefore);
        });

        await().atMost(WAIT).until(() -> rows.findById(a).map(RecipeNutrition::status)
                .filter(NutritionStatus.AVAILABLE::equals).isPresent());
        awaitDone(a);
        assertThat(rows.findById(a).orElseThrow().kcal()).isEqualTo(600);
        assertThat(attempts(a)).singleElement()
                .satisfies(attempt -> assertThat(attempt.get("outcome")).isEqualTo("SUCCESS"));
    }

    @Test
    void aRolledBackRecalculationQueuesNothing() {
        long a = seed.recipeA();
        int callsBefore = llm.requests().size();

        transaction.executeWithoutResult(status -> {
            admin.recalculate(a, actor);
            status.setRollbackOnly();
        });

        assertThat(queue.isQueued(a)).isFalse();
        assertThat(queue.contains(a, inputs.build(a).orElseThrow().fingerprint())).isFalse();
        assertThat(rows.findById(a)).isEmpty();
        assertThat(llm.requests()).hasSize(callsBefore);
    }

    @Test
    void aFailedEstimateWithTheSameInputIsAskedAgain() { // FR-006
        long a = seed.recipeA();
        String fp = inputs.build(a).orElseThrow().fingerprint();
        rows.upsertCalculating(a, fp);
        rows.markFailedIfFingerprint(a, fp, FailureReason.AI_ERROR);
        llm.thenReply(NEWER);

        admin.recalculate(a, actor);
        awaitDone(a);

        RecipeNutrition row = rows.findById(a).orElseThrow();
        assertThat(row.status()).isEqualTo(NutritionStatus.AVAILABLE);
        assertThat(row.kcal()).isEqualTo(600);
    }
}
