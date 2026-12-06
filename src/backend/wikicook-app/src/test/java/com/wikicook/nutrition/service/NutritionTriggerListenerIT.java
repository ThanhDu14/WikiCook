package com.wikicook.nutrition.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;

import com.wikicook.admin.dto.ApproveRecipeRequest;
import com.wikicook.admin.service.RecipeModerationService;
import com.wikicook.ai.quota.AiTrigger;
import com.wikicook.nutrition.NutritionSeed;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.domain.NutritionStatus;
import com.wikicook.nutrition.domain.RecipeNutrition;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.common.event.RecipePublishedEvent;
import com.wikicook.common.event.RecipesImportedEvent;
import com.wikicook.support.AbstractPostgresIT;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * T030: publishing starts an estimate only after commit and never fails because of nutrition (FR-001, FR-002). The
 * worker is off so the queue can be inspected; the spied queue plays "full" and "broken".
 */
@SpringBootTest(properties = "wikicook.ai.nutrition.worker-enabled=false")
class NutritionTriggerListenerIT extends AbstractPostgresIT {

    @Autowired
    ApplicationEventPublisher events;

    @Autowired
    TransactionTemplate transaction;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    RecipeNutritionRepository rows;

    @Autowired
    RecipeModerationService moderation;

    @MockitoSpyBean
    NutritionQueue queue;

    private NutritionSeed seed;

    @BeforeEach
    void setUp() {
        queue.clear();
        seed = new NutritionSeed(jdbc);
    }

    @AfterEach
    void tearDown() {
        reset(queue);
        queue.clear();
    }

    private void publishInTransaction(Object event) {
        transaction.executeWithoutResult(status -> events.publishEvent(event));
    }

    @Test
    void approvingAPendingRecipeThroughModerationStartsAnEstimate() { // US2-1, FR-001: the real 100 approval path
        long a = seed.recipeA();
        jdbc.update("UPDATE recipes SET status = 'PENDING', submitted_at = now() WHERE id = ?", a);
        int version = jdbc.queryForObject("SELECT version FROM recipes WHERE id = ?", Integer.class, a);

        moderation.approveRecipe(a, seed.admin(), new ApproveRecipeRequest(version, null, null));

        assertThat(rows.findById(a)).get().extracting(RecipeNutrition::status).isEqualTo(NutritionStatus.CALCULATING);
        assertThat(queue.pending()).singleElement().satisfies(task -> {
            assertThat(task.recipeId()).isEqualTo(a);
            assertThat(task.trigger()).isEqualTo(AiTrigger.APPROVAL);
        });
    }

    @Test
    void publishCommittedStartsOneApprovalEstimate() { // US2-1, FR-001
        long a = seed.recipeA();

        publishInTransaction(new RecipePublishedEvent(a));

        RecipeNutrition row = rows.findById(a).orElseThrow();
        assertThat(row.status()).isEqualTo(NutritionStatus.CALCULATING);
        assertThat(row.inputFingerprint()).hasSize(64);
        assertThat(queue.pending()).singleElement().satisfies(task -> {
            assertThat(task.recipeId()).isEqualTo(a);
            assertThat(task.trigger()).isEqualTo(AiTrigger.APPROVAL);
            assertThat(task.fingerprint()).isEqualTo(row.inputFingerprint());
            assertThat(task.actorId()).isNull();
        });
    }

    @Test
    void rolledBackPublishStartsNothing() { // FR-002
        long a = seed.recipeA();

        assertThatThrownBy(() -> transaction.executeWithoutResult(status -> {
            events.publishEvent(new RecipePublishedEvent(a));
            throw new IllegalStateException("the approval failed");
        })).isInstanceOf(IllegalStateException.class);

        assertThat(rows.findById(a)).isEmpty();
        assertThat(queue.pending()).isEmpty();
    }

    @Test
    void fullQueueFailsTheEstimateButNotThePublish() { // FR-002
        long a = seed.recipeA();
        doReturn(false).when(queue).offer(any());

        publishInTransaction(new RecipePublishedEvent(a));

        RecipeNutrition row = rows.findById(a).orElseThrow();
        assertThat(row.status()).isEqualTo(NutritionStatus.FAILED);
        assertThat(row.lastError()).isEqualTo(FailureReason.QUEUE_FULL);
    }

    @Test
    void aListenerErrorNeverReachesThePublisher() { // FR-002
        long a = seed.recipeA();
        doThrow(new IllegalStateException("queue broken")).when(queue).offer(any());

        transaction.executeWithoutResult(status -> {
            jdbc.update("UPDATE recipes SET title = 'Phở bò tái' WHERE id = ?", a);
            events.publishEvent(new RecipePublishedEvent(a));
        });

        assertThat(jdbc.queryForObject("SELECT title FROM recipes WHERE id = ?", String.class, a))
                .as("the publishing transaction committed").isEqualTo("Phở bò tái");
        RecipeNutrition row = rows.findById(a).orElseThrow();
        assertThat(row.status()).isEqualTo(NutritionStatus.FAILED);
        assertThat(row.lastError()).isEqualTo(FailureReason.QUEUE_FULL);
    }

    @Test
    void importStartsOneImportEstimatePerRecipe() { // FR-001
        long a = seed.recipeA();
        long b = seed.recipeB();
        long c = seed.recipeC();

        publishInTransaction(new RecipesImportedEvent(List.of(a, b, c)));

        assertThat(queue.pending()).extracting(NutritionTask::recipeId).containsExactly(a, b, c);
        assertThat(queue.pending()).extracting(NutritionTask::trigger).containsOnly(AiTrigger.IMPORT);
        assertThat(List.of(a, b, c)).allSatisfy(id ->
                assertThat(rows.findById(id).map(RecipeNutrition::status))
                        .contains(NutritionStatus.CALCULATING));
    }

    @Test
    void anUnknownRecipeIsIgnored() {
        publishInTransaction(new RecipePublishedEvent(Long.MAX_VALUE));

        assertThat(queue.pending()).isEmpty();
    }
}
