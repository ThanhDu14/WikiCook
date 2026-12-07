package com.wikicook.aiplanner.embedding;

import com.wikicook.ai.AiUnavailableException;
import com.wikicook.ai.config.AiAsyncConfig;
import com.wikicook.ai.embedding.EmbeddingClient;
import com.wikicook.ai.embedding.EmbeddingTask;
import com.wikicook.aiplanner.repository.RecipeEmbeddingRepository;
import com.wikicook.aiplanner.repository.RecipeEmbeddingRepository.PublishedRecipe;
import com.wikicook.common.event.RecipeArchivedEvent;
import com.wikicook.common.event.RecipePublishedEvent;
import com.wikicook.common.event.RecipeRevisionApprovedEvent;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Asynchronous post-commit listener keeping {@code recipe_embeddings} synchronized when moderation publishes,
 * updates, or archives a recipe (FR-018, Edge Case 9, {@code 031/contracts/integration.md} §2).
 *
 * <p>Runs on {@link AiAsyncConfig#AI_TASK_EXECUTOR} (virtual threads) after the moderation transaction commits,
 * catching all AI/runtime failures so moderation latency and commits are never affected. The nightly
 * {@link EmbeddingReconcileJob} serves as the durable catch-up safety net if a live provider call fails.
 */
@Component
public class RecipeEmbeddingEventListener {

    private static final Logger log = LoggerFactory.getLogger(RecipeEmbeddingEventListener.class);

    private final RecipeEmbeddingRepository embeddings;
    private final EmbeddingTextBuilder textBuilder;
    private final EmbeddingClient client;

    public RecipeEmbeddingEventListener(
            RecipeEmbeddingRepository embeddings,
            EmbeddingTextBuilder textBuilder,
            EmbeddingClient client) {
        this.embeddings = embeddings;
        this.textBuilder = textBuilder;
        this.client = client;
    }

    @Async(AiAsyncConfig.AI_TASK_EXECUTOR)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onRecipePublished(RecipePublishedEvent event) {
        embedIfStale(event.recipeId());
    }

    @Async(AiAsyncConfig.AI_TASK_EXECUTOR)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onRecipeRevisionApproved(RecipeRevisionApprovedEvent event) {
        embedIfStale(event.recipeId());
    }

    @Async(AiAsyncConfig.AI_TASK_EXECUTOR)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onRecipeArchived(RecipeArchivedEvent event) {
        try {
            embeddings.deleteByRecipeId(event.recipeId());
        } catch (RuntimeException e) {
            log.warn("Failed to remove embedding for archived recipe {}: {}", event.recipeId(), e.getMessage());
        }
    }

    private void embedIfStale(long recipeId) {
        try {
            Optional<PublishedRecipe> publishedOpt = embeddings.findPublishedById(recipeId);
            if (publishedOpt.isEmpty()) {
                return;
            }
            PublishedRecipe published = publishedOpt.get();
            EmbeddingText text = textBuilder.build(published.source());
            String model = client.model();
            if (text.contentHash().equals(published.contentHash()) && model.equals(published.model())) {
                return;
            }
            float[] vector = client.embed(text.text(), EmbeddingTask.RETRIEVAL_DOCUMENT);
            embeddings.upsert(recipeId, vector, model, text.contentHash());
        } catch (AiUnavailableException e) {
            log.warn("AI embedding unavailable for recipe {} (will reconcile nightly): {}", recipeId, e.getMessage());
        } catch (RuntimeException e) {
            log.warn("Unexpected error embedding recipe {}: {}", recipeId, e.getMessage());
        }
    }
}
