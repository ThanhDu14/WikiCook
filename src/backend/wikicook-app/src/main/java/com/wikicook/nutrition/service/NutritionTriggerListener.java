package com.wikicook.nutrition.service;

import com.wikicook.ai.quota.AiTrigger;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.domain.RecipeNutrition;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.common.event.RecipePublishedEvent;
import com.wikicook.common.event.RecipeRevisionApprovedEvent;
import com.wikicook.common.event.RecipesImportedEvent;
import java.time.Clock;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Starts an estimate when a recipe is published, imported or revised (FR-001, US5), only after the publishing transaction committed:
 * a rollback starts nothing (FR-002). The listener only computes the fingerprint, writes the {@code CALCULATING} row in
 * its own transaction and queues the work; it never calls the AI and never throws back at the publisher. A full or
 * broken queue fails the estimate with {@code QUEUE_FULL} instead.
 */
@Component
public class NutritionTriggerListener {

    private static final Logger log = LoggerFactory.getLogger(NutritionTriggerListener.class);

    private final EstimationInputBuilder inputs;
    private final RecipeNutritionRepository rows;
    private final NutritionQueue queue;
    private final TransactionTemplate newTransaction;
    private final Clock clock;

    public NutritionTriggerListener(EstimationInputBuilder inputs, RecipeNutritionRepository rows,
                                    NutritionQueue queue, PlatformTransactionManager transactions, Clock clock) {
        this.inputs = inputs;
        this.rows = rows;
        this.queue = queue;
        this.newTransaction = new TransactionTemplate(transactions);
        this.newTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        this.clock = clock;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onPublished(RecipePublishedEvent event) {
        start(event.recipeId(), AiTrigger.APPROVAL);
    }

    /** A revision that changed neither ingredients nor servings keeps the estimate as it is (US5-2, FR-008). */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onRevisionApproved(RecipeRevisionApprovedEvent event) {
        if (event.ingredientsOrServingsChanged()) {
            start(event.recipeId(), AiTrigger.REVISION);
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onImported(RecipesImportedEvent event) {
        event.recipeIds().forEach(id -> start(id, AiTrigger.IMPORT));
    }

    private void start(long recipeId, AiTrigger trigger) {
        String fingerprint = null;
        try {
            Optional<EstimationInput> input = inputs.build(recipeId);
            if (input.isEmpty()) {
                return;
            }
            String fp = input.get().fingerprint();
            if (rows.findById(recipeId).map(RecipeNutrition::inputFingerprint).filter(fp::equals).isPresent()) {
                return; // same input as the stored row, whatever its status: never asked again (R5, FR-006, US5-4)
            }
            fingerprint = fp;
            newTransaction.executeWithoutResult(status -> rows.upsertCalculating(recipeId, fp));
            if (!queue.offer(new NutritionTask(recipeId, fp, trigger, null, clock.instant()))) {
                markQueueFull(recipeId, fp);
            }
        } catch (RuntimeException e) {
            log.warn("Nutrition estimate of recipe {} could not be queued: {}", recipeId,
                    e.getClass().getSimpleName());
            if (fingerprint != null) {
                markQueueFull(recipeId, fingerprint);
            }
        }
    }

    private void markQueueFull(long recipeId, String fingerprint) {
        try {
            newTransaction.executeWithoutResult(status ->
                    rows.markFailedIfFingerprint(recipeId, fingerprint, FailureReason.QUEUE_FULL));
        } catch (RuntimeException e) {
            log.warn("Nutrition estimate of recipe {} stays CALCULATING until the next restart", recipeId);
        }
    }
}
