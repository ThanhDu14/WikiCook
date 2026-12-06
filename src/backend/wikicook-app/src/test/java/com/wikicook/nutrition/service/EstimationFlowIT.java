package com.wikicook.nutrition.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.wikicook.ai.testing.FakeLlmClient;
import com.wikicook.nutrition.NutritionSeed;
import com.wikicook.nutrition.domain.DietLabel;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.domain.NutritionStatus;
import com.wikicook.nutrition.domain.RecipeNutrition;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.common.event.RecipePublishedEvent;
import com.wikicook.common.event.RecipesImportedEvent;
import com.wikicook.support.AbstractPostgresIT;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * T031: publish → background worker → stored estimate, with the fake LLM (quickstart N1, N2, N5, N6, N16–N18). The
 * timeout is 2 s instead of 60 s and the daily cap gives nutrition 1 call (total 4 × 0.3), so each test starts from an
 * empty nutrition log.
 */
@SpringBootTest(properties = {
        "wikicook.ai.llm.timeout=2s",
        "wikicook.ai.nutrition.min-interval=0s",
        "wikicook.ai.daily-cap.total=4"})
@Import(EstimationFlowIT.FakeLlm.class)
class EstimationFlowIT extends AbstractPostgresIT {

    private static final Duration WAIT = Duration.ofSeconds(15);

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
    ApplicationEventPublisher events;

    @Autowired
    TransactionTemplate transaction;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    RecipeNutritionRepository rows;

    private NutritionSeed seed;

    @BeforeEach
    void setUp() {
        jdbc.update("DELETE FROM ai_requests WHERE feature = 'NUTRITION'");
        seed = new NutritionSeed(jdbc);
    }

    private static String fixture(String file) {
        try (InputStream in = EstimationFlowIT.class.getResourceAsStream("/nutrition/llm-responses/" + file)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private void publish(Object event) {
        transaction.executeWithoutResult(status -> events.publishEvent(event));
    }

    private RecipeNutrition awaitFinished(long recipeId) {
        await().atMost(WAIT).until(() -> rows.findById(recipeId)
                .filter(row -> row.status() != NutritionStatus.CALCULATING).isPresent());
        return rows.findById(recipeId).orElseThrow();
    }

    private List<Map<String, Object>> attempts(long recipeId) {
        return jdbc.queryForList("""
                SELECT feature, trigger, outcome, called_llm, counted, reason FROM ai_requests
                 WHERE recipe_id = ? ORDER BY id
                """, recipeId);
    }

    @Test
    void publishedRecipeGetsItsEstimateWithOneLoggedCall() { // US2-1, US2-2, N1, N2
        long a = seed.recipeA();
        llm.thenReply(fixture("valid.json"));
        int callsBefore = llm.requests().size();

        publish(new RecipePublishedEvent(a));

        RecipeNutrition row = awaitFinished(a);
        assertThat(row.status()).isEqualTo(NutritionStatus.AVAILABLE);
        assertThat(row.kcal()).isEqualTo(520);
        assertThat(row.dietLabels()).containsExactly(DietLabel.DAIRY_FREE, DietLabel.NUT_FREE);
        assertThat(row.lowConfidence()).isFalse();
        assertThat(row.computedAt()).isNotNull();
        assertThat(llm.requests()).hasSize(callsBefore + 1);
        assertThat(attempts(a)).singleElement().satisfies(attempt -> {
            assertThat(attempt.get("feature")).isEqualTo("NUTRITION");
            assertThat(attempt.get("trigger")).isEqualTo("APPROVAL");
            assertThat(attempt.get("outcome")).isEqualTo("SUCCESS");
            assertThat(attempt.get("called_llm")).isEqualTo(true);
            assertThat(attempt.get("counted")).isEqualTo(false);
        });
    }

    @Test
    void onlyToTasteIngredientsNeverCallTheLlm() { // N5
        long d = seed.recipeD();
        int callsBefore = llm.requests().size();

        publish(new RecipePublishedEvent(d));

        RecipeNutrition row = awaitFinished(d);
        assertThat(row.status()).isEqualTo(NutritionStatus.FAILED);
        assertThat(row.lastError()).isEqualTo(FailureReason.NOTHING_TO_ESTIMATE);
        assertThat(llm.requests()).hasSize(callsBefore);
        assertThat(attempts(d)).singleElement().satisfies(attempt -> {
            assertThat(attempt.get("called_llm")).isEqualTo(false);
            assertThat(attempt.get("reason")).isEqualTo("NOTHING_TO_ESTIMATE");
        });
    }

    @Test
    void noServingsNeverCallsTheLlm() { // N6
        long e = seed.recipeE();
        int callsBefore = llm.requests().size();

        publish(new RecipePublishedEvent(e));

        assertThat(awaitFinished(e).lastError()).isEqualTo(FailureReason.NO_SERVINGS);
        assertThat(llm.requests()).hasSize(callsBefore);
    }

    @Test
    void providerDownFailsTheEstimateAndPublishStaysFast() { // US2-4, N16
        long a = seed.recipeA();
        llm.thenFail();

        long start = System.nanoTime();
        publish(new RecipePublishedEvent(a));
        Duration publishTime = Duration.ofNanos(System.nanoTime() - start);

        assertThat(publishTime).isLessThan(Duration.ofSeconds(1));
        RecipeNutrition row = awaitFinished(a);
        assertThat(row.status()).isEqualTo(NutritionStatus.FAILED);
        assertThat(row.lastError()).isEqualTo(FailureReason.AI_ERROR);
        assertThat(attempts(a)).singleElement().satisfies(attempt -> {
            assertThat(attempt.get("outcome")).isEqualTo("FAILED");
            assertThat(attempt.get("reason")).isEqualTo("AI_ERROR");
        });
    }

    @Test
    void slowProviderTimesOut() { // N17: the fake sleeps past the 2 s timeout
        long a = seed.recipeA();
        llm.thenSleep(Duration.ofSeconds(5), fixture("valid.json"));

        publish(new RecipePublishedEvent(a));

        RecipeNutrition row = awaitFinished(a);
        assertThat(row.lastError()).isEqualTo(FailureReason.TIMEOUT);
        assertThat(attempts(a)).singleElement().satisfies(attempt ->
                assertThat(attempt.get("outcome")).isEqualTo("TIMEOUT"));
    }

    @Test
    void importBeyondTheDailyCapFailsTheRestWithUsageCap() { // edge case "seed import", N18
        long first = seed.recipeA();
        long second = seed.recipeA();
        long third = seed.recipeA();
        llm.thenReply(fixture("valid.json"));
        int callsBefore = llm.requests().size();

        publish(new RecipesImportedEvent(List.of(first, second, third)));

        assertThat(awaitFinished(first).status()).isEqualTo(NutritionStatus.AVAILABLE);
        assertThat(awaitFinished(second).lastError()).isEqualTo(FailureReason.USAGE_CAP);
        assertThat(awaitFinished(third).lastError()).isEqualTo(FailureReason.USAGE_CAP);
        assertThat(llm.requests()).hasSize(callsBefore + 1);
        assertThat(attempts(third)).singleElement().satisfies(attempt -> {
            assertThat(attempt.get("outcome")).isEqualTo("QUOTA_CAP");
            assertThat(attempt.get("called_llm")).isEqualTo(false);
        });
    }
}
