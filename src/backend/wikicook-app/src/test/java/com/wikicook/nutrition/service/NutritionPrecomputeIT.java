package com.wikicook.nutrition.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.ai.AiOverloadedException;
import com.wikicook.ai.AiRateLimitedException;
import com.wikicook.ai.config.AiProperties;
import com.wikicook.ai.llm.LlmClient;
import com.wikicook.ai.llm.LlmRequest;
import com.wikicook.ai.llm.LlmResult;
import com.wikicook.ai.quota.AiQuotaService;
import com.wikicook.ai.quota.AiRequestRepository;
import com.wikicook.ai.testing.MutableClock;
import com.wikicook.nutrition.NutritionSeed;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.domain.NutritionStatus;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.support.AbstractPostgresIT;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

/** The operator's bulk run: many recipes per call, same checks, resumable, stops when the quota is used up. */
@SpringBootTest(properties = {
        "wikicook.ai.nutrition.worker-enabled=false",
        "wikicook.ai.daily-cap.total=7"}) // floor(7 × 0.3) = 2 provider calls
class NutritionPrecomputeIT extends AbstractPostgresIT {

    /** Recipe A has three counted ingredients: 1600 kcal together, 400 per serving. */
    private static final String A = reply(1, "\"GLUTEN_FREE\"", item(1000, 20, 200, 13), item(580, 59, 0, 38), item(20, 1, 0, 2));
    private static final String B = reply(2, "", item(400, 10, 90, 0));
    private static final String B_WRONG = reply(2, "", item(4000, 10, 20, 0));

    private static String item(int kcal, int protein, int carbs, int fat) {
        return "{\"kcal\":%d,\"protein_g\":%d,\"carbs_g\":%d,\"fat_g\":%d}".formatted(kcal, protein, carbs, fat);
    }

    private static String reply(int n, String labels, String... items) {
        return "{\"n\":%d,\"items\":[%s],\"diet_labels\":[%s]}".formatted(n, String.join(",", items), labels);
    }

    @Autowired
    JdbcTemplate jdbc;
    @Autowired
    EstimationInputBuilder inputs;
    @Autowired
    NutritionPromptBuilder prompts;
    @Autowired
    NutritionValidator validator;
    @Autowired
    EstimationService estimations;
    @Autowired
    RecipeNutritionRepository rows;
    @Autowired
    AiQuotaService quota;
    @Autowired
    AiProperties ai;
    @Autowired
    TransactionTemplate transaction;
    @Autowired
    ObjectMapper json;

    private final Deque<Object> script = new ArrayDeque<>();
    private final List<LlmRequest> requests = new ArrayList<>();
    private final List<Duration> sleeps = new ArrayList<>();
    private LlmClient llm;
    private NutritionPrecompute precompute;
    private long a;
    private long b;

    @BeforeEach
    void setUp() {
        jdbc.update("DELETE FROM ai_requests WHERE feature = 'NUTRITION'");
        NutritionSeed seed = new NutritionSeed(jdbc);
        a = seed.recipeA();
        b = seed.recipeB();
        llm = (request, timeout, token) -> {
            requests.add(request);
            assertThat(jdbc.queryForObject(
                    "SELECT count(*) FROM ai_requests WHERE feature = 'NUTRITION' AND called_llm", Integer.class))
                    .as("a place is reserved before each provider call").isEqualTo(requests.size());
            Object step = script.remove();
            if (step instanceof RuntimeException e) {
                throw e;
            }
            return new LlmResult((String) step, "fake");
        };
        precompute = new NutritionPrecompute(jdbc, inputs, prompts, llm, validator, estimations, rows, quota,
                Duration.ZERO, ai, transaction, Clock.systemUTC(), json, sleeps::add);
    }

    @Test
    void retryWaitsForTheRestOfTheSharedInterval(@Autowired AiRequestRepository history)
            throws InterruptedException {
        MutableClock time = new MutableClock(java.time.Instant.parse("2026-12-27T01:00:00Z"));
        AiQuotaService shared = new AiQuotaService(history, transaction, ai.dailyCap(), time);
        NutritionPrecompute paced = new NutritionPrecompute(jdbc, inputs, prompts, llm, validator, estimations, rows,
                shared, Duration.ofSeconds(8), ai, transaction, time, json, delay -> {
                    sleeps.add(delay);
                    time.set(time.instant().plus(delay));
                });
        script.add(new AiOverloadedException("HTTP 503"));
        script.add("[" + A + "]");

        assertThat(paced.run(List.of(a), 10)).isEqualTo(new NutritionPrecompute.Summary(1, 0, 2, false));
        assertThat(sleeps).containsExactly(Duration.ofSeconds(5), Duration.ofSeconds(3));
    }

    @Test
    void exhaustedCapRefusesTheEntireRunWithoutCallingTheProvider() throws InterruptedException {
        script.add("[" + A + "]");
        script.add("[" + A + "]");
        NutritionSeed seed = new NutritionSeed(jdbc);
        long c = seed.recipeB();
        assertThat(precompute.run(List.of(seed.recipeA(), seed.recipeA()), 1).stored()).isEqualTo(2);

        assertThat(precompute.run(List.of(a, b, c), 2))
                .isEqualTo(new NutritionPrecompute.Summary(0, 0, 0, true));
        assertThat(requests).hasSize(2);
        for (long id : List.of(a, b, c)) {
            assertThat(rows.findById(id).orElseThrow()).satisfies(row -> {
                assertThat(row.status()).isEqualTo(NutritionStatus.FAILED);
                assertThat(row.lastError()).isEqualTo(FailureReason.USAGE_CAP);
            });
            assertThat(jdbc.queryForObject("""
                    SELECT count(*) FROM ai_requests WHERE recipe_id = ? AND outcome = 'QUOTA_CAP'
                    AND reason = 'USAGE_CAP' AND NOT called_llm
                    """, Integer.class, id)).isEqualTo(1);
        }
        assertThat(precompute.pending(10_000)).contains(a, b, c);
    }

    @Test
    void aRetryCannotExceedTheDailyCap() throws InterruptedException {
        script.add("[" + A + "]");
        script.add(new AiOverloadedException("HTTP 503"));
        assertThat(precompute.run(List.of(a, b), 1))
                .isEqualTo(new NutritionPrecompute.Summary(1, 0, 2, true));
        assertThat(requests).hasSize(2);
        assertThat(rows.findById(a).orElseThrow().status()).isEqualTo(NutritionStatus.AVAILABLE);
        assertThat(rows.findById(b).orElseThrow().lastError()).isEqualTo(FailureReason.USAGE_CAP);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM ai_requests WHERE recipe_id IN (?, ?) AND called_llm",
                Integer.class, a, b)).isEqualTo(2);
    }

    @Test
    void oneCallStoresEveryRecipeOfTheBatch() throws InterruptedException {
        script.add("[" + B + "," + A + "]"); // the order of the reply does not matter

        NutritionPrecompute.Summary summary = precompute.run(List.of(a, b), 10);

        assertThat(summary).isEqualTo(new NutritionPrecompute.Summary(2, 0, 1, false));
        assertThat(requests).singleElement().satisfies(request -> assertThat(request.userPrompt())
                .contains("### Công thức 1", "Bánh phở", "### Công thức 2", "Bí đỏ").doesNotContain("Phở bò"));
        assertThat(rows.findById(a).orElseThrow()).satisfies(row -> {
            assertThat(row.status()).isEqualTo(NutritionStatus.AVAILABLE);
            assertThat(row.kcal()).as("per serving, 4 servings").isEqualTo(400);
            assertThat(row.dietLabels()).as("the catalogue says gluten").isEmpty();
        });
        assertThat(rows.findById(b).orElseThrow().kcal()).isEqualTo(200);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM ai_requests WHERE recipe_id IN (?, ?) AND called_llm",
                Integer.class, a, b)).as("one LLM call, one counted").isEqualTo(1);
        assertThat(precompute.pending(10_000)).doesNotContain(a, b);
    }

    @Test
    void aWrongEstimateIsRejectedAlone() throws InterruptedException {
        script.add("[" + A + "," + B_WRONG + "]");

        assertThat(precompute.run(List.of(a, b), 10)).isEqualTo(new NutritionPrecompute.Summary(1, 1, 1, false));

        assertThat(rows.findById(a).orElseThrow().status()).isEqualTo(NutritionStatus.AVAILABLE);
        assertThat(rows.findById(b).orElseThrow().lastError()).isEqualTo(FailureReason.MACRO_MISMATCH);
        assertThat(precompute.pending(10_000)).as("not asked again by itself").doesNotContain(b);
    }

    @Test
    void aRecipeMissingFromTheReplyStaysPending() throws InterruptedException {
        script.add("[" + A + "]");

        precompute.run(List.of(a, b), 10);

        assertThat(rows.findById(b)).isEmpty();
        assertThat(precompute.pending(10_000)).contains(b);
    }

    @Test
    void aReplyThatSkipsAnIngredientIsNotStored() throws InterruptedException {
        script.add("[" + reply(1, "", item(1000, 20, 200, 13), item(580, 59, 0, 38)) + "]");

        precompute.run(List.of(a), 10);

        assertThat(rows.findById(a)).isEmpty();
    }

    @Test
    void aUsedUpQuotaStopsTheRunAndKeepsTheRestPending() throws InterruptedException {
        script.add(new AiRateLimitedException("Gemini returned HTTP 429"));
        script.add(new AiRateLimitedException("Gemini returned HTTP 429"));

        NutritionPrecompute.Summary summary = precompute.run(List.of(a, b), 1);

        assertThat(summary.stoppedEarly()).isTrue();
        assertThat(requests).as("one try after the minute, then no more").hasSize(2);
        assertThat(sleeps).contains(NutritionPrecompute.QUOTA_WAIT);
        assertThat(precompute.pending(10_000)).contains(a, b);
    }

    @Test
    void runsSideBySideShareTheRecipesWithoutOverlap() {
        List<Long> parts = new ArrayList<>();
        for (int shard = 0; shard < 4; shard++) {
            parts.addAll(precompute.pending(10_000, shard, 4));
        }

        assertThat(parts).contains(a, b).doesNotHaveDuplicates()
                .containsExactlyInAnyOrderElementsOf(precompute.pending(10_000));
    }

    @Test
    void anOverloadedProviderIsAskedAgain() throws InterruptedException {
        script.add(new AiOverloadedException("Gemini returned HTTP 503"));
        script.add("[" + A + "]");

        assertThat(precompute.run(List.of(a), 10).stored()).isEqualTo(1);
    }
}
