package com.wikicook.nutrition.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.wikicook.ai.quota.AiTrigger;
import com.wikicook.ai.testing.FakeLlmClient;
import com.wikicook.common.event.RecipePublishedEvent;
import com.wikicook.common.event.RecipeRevisionApprovedEvent;
import com.wikicook.nutrition.NutritionSeed;
import com.wikicook.nutrition.api.NutritionVisibilitySql;
import com.wikicook.nutrition.domain.NutritionStatus;
import com.wikicook.nutrition.domain.RecipeNutrition;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.nutrition.service.exception.RecipeNotFoundException;
import com.wikicook.support.AbstractPostgresIT;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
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
 * T052: two tasks for the same recipe and input call the AI once (edge case "two triggers"); a recipe archived while
 * its estimate runs still gets the result stored, but nothing shows it (edge case, FR-021).
 */
@SpringBootTest(properties = {
        "wikicook.ai.llm.timeout=5s",
        "wikicook.ai.nutrition.min-interval=0s"})
@Import(DuplicateTriggerIT.FakeLlm.class)
class DuplicateTriggerIT extends AbstractPostgresIT {

    private static final Duration WAIT = Duration.ofSeconds(20);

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

    @Autowired
    EstimationInputBuilder inputs;

    @Autowired
    NutritionQueue queue;

    private NutritionSeed seed;

    @BeforeEach
    void setUp() {
        jdbc.update("DELETE FROM ai_requests WHERE feature = 'NUTRITION'");
        seed = new NutritionSeed(jdbc);
    }

    private static String fixture(String file) {
        try (InputStream in = DuplicateTriggerIT.class.getResourceAsStream("/nutrition/llm-responses/" + file)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private void publish(Object event) {
        transaction.executeWithoutResult(status -> events.publishEvent(event));
    }

    private String fingerprintOf(long recipeId) {
        return inputs.build(recipeId).orElseThrow().fingerprint();
    }

    private List<Map<String, Object>> attempts(long recipeId) {
        return jdbc.queryForList("SELECT trigger, outcome, reason FROM ai_requests WHERE recipe_id = ? ORDER BY id",
                recipeId);
    }

    @Autowired
    NutritionReadService reads;

    @Test
    void sameRecipeAndInputQueuedTwiceCallsTheLlmOnce() {
        long a = seed.recipeA();
        String fp = fingerprintOf(a);
        llm.thenSleep(Duration.ofMillis(800), fixture("valid.json"));
        int callsBefore = llm.requests().size();

        rows.upsertCalculating(a, fp);
        queue.offer(new NutritionTask(a, fp, AiTrigger.APPROVAL, null, Instant.now()));
        queue.offer(new NutritionTask(a, fp, AiTrigger.APPROVAL, null, Instant.now()));
        await().atMost(WAIT).until(() -> llm.requests().size() == callsBefore + 1);
        queue.offer(new NutritionTask(a, fp, AiTrigger.ADMIN_RECALC, seed.admin(), Instant.now()));

        await().atMost(WAIT).until(() -> !queue.isQueued(a));
        assertThat(rows.findById(a).orElseThrow().status()).isEqualTo(NutritionStatus.AVAILABLE);
        assertThat(llm.requests()).hasSize(callsBefore + 1);
        assertThat(attempts(a)).hasSize(1);
    }

    @Test
    void recipeArchivedWhileCalculatingStoresTheResultButShowsNothing() {
        long a = seed.recipeA();
        llm.thenSleep(Duration.ofMillis(800), fixture("valid.json"));
        int callsBefore = llm.requests().size();

        publish(new RecipePublishedEvent(a));
        await().atMost(WAIT).until(() -> llm.requests().size() == callsBefore + 1);
        jdbc.update("UPDATE recipes SET status = 'ARCHIVED' WHERE id = ?", a);

        await().atMost(WAIT).until(() -> !queue.isQueued(a));
        assertThat(rows.findById(a).orElseThrow().status()).isEqualTo(NutritionStatus.AVAILABLE);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM recipes r JOIN recipe_nutrition n ON n.recipe_id = r.id"
                + " WHERE r.id = ? AND " + NutritionVisibilitySql.visible("r", "n"), Long.class, a)).isZero();
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> reads.getForRecipe(a))
                .isInstanceOf(RecipeNotFoundException.class);
    }
}
