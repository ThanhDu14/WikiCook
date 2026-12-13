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
 * T051: a result that comes back after a newer revision was approved is dropped ({@code STALE}), and the row ends with
 * the newer estimate (edge case, FR-005, quickstart N14).
 */
@SpringBootTest(properties = {
        "wikicook.ai.llm.timeout=5s",
        "wikicook.ai.nutrition.min-interval=0s"})
@Import(StaleResultIT.FakeLlm.class)
class StaleResultIT extends AbstractPostgresIT {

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
        try (InputStream in = StaleResultIT.class.getResourceAsStream("/nutrition/llm-responses/" + file)) {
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

    @Test
    void lateResultOfAnOlderVersionIsDroppedAndTheNewerOneIsStored() {
        long a = seed.recipeA();
        llm.thenSleep(Duration.ofMillis(1500), fixture("valid.json")).thenReply(fixture("valid.json"));
        int callsBefore = llm.requests().size();

        publish(new RecipePublishedEvent(a));
        await().atMost(WAIT).until(() -> llm.requests().size() == callsBefore + 1);
        jdbc.update("UPDATE recipe_ingredients SET quantity = 500 WHERE recipe_id = ? AND position = 1", a);
        String newer = fingerprintOf(a);
        publish(new RecipeRevisionApprovedEvent(a, true));

        await().atMost(WAIT).until(() -> attempts(a).size() == 2 && !queue.isQueued(a));
        RecipeNutrition row = rows.findById(a).orElseThrow();
        assertThat(row.status()).isEqualTo(NutritionStatus.AVAILABLE);
        assertThat(row.inputFingerprint()).isEqualTo(newer);
        assertThat(attempts(a)).extracting(attempt -> attempt.get("trigger"), attempt -> attempt.get("reason"))
                .containsExactly(org.assertj.core.groups.Tuple.tuple("APPROVAL", "STALE"),
                        org.assertj.core.groups.Tuple.tuple("REVISION", null));
    }
}
