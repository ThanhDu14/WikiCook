package com.wikicook.recipe.service;

import com.wikicook.recipe.domain.Recipe;
import com.wikicook.recipe.domain.RecipeStatus;
import com.wikicook.recipe.domain.RecipeStatusHistory;
import com.wikicook.recipe.dto.IssueDto;
import com.wikicook.recipe.dto.RecipeDraftDto;
import com.wikicook.recipe.repository.RecipeRepository;
import com.wikicook.recipe.repository.RecipeStatusHistoryRepository;
import com.wikicook.recipe.service.RecipeDocuments.Stored;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The author transitions of week 7 (research R10): create (→ DRAFT), submit (DRAFT → PENDING). Each writes a
 * {@code recipe_status_history} row with the actor (FR-029). Repeating a transition that already happened answers
 * 200 without a second row (FR-022); any other transition is 409 {@code INVALID_TRANSITION}. Limits (FR-030): 20 open
 * drafts per author, 10 submissions per author in 24 h. Moderator transitions belong to spec 100.
 */
@Service
public class RecipeLifecycleService {

    public static final int DRAFT_LIMIT = 20;
    public static final int SUBMIT_LIMIT = 10;
    public static final Duration SUBMIT_WINDOW = Duration.ofHours(24);

    private final RecipeRepository recipes;
    private final RecipeStatusHistoryRepository history;
    private final RecipeDocuments documents;
    private final Clock clock;

    public RecipeLifecycleService(RecipeRepository recipes, RecipeStatusHistoryRepository history,
                                  RecipeDocuments documents, Clock clock) {
        this.recipes = recipes;
        this.history = history;
        this.documents = documents;
        this.clock = clock;
    }

    /** {@code created = false}: the same author sent this {@code clientDraftId} before (research R3). */
    public record Created(RecipeDraftDto draft, boolean created) {
    }

    @Transactional
    public Created create(long authorId, UUID clientDraftId) {
        Optional<Recipe> existing = recipes.findByAuthorIdAndClientDraftId(authorId, clientDraftId);
        if (existing.isPresent()) {
            return new Created(documents.toDto(existing.get()), false);
        }
        if (recipes.countByAuthorIdAndStatus(authorId, RecipeStatus.DRAFT) >= DRAFT_LIMIT) {
            throw RecipeException.draftLimit();
        }
        Instant now = clock.instant();
        boolean inserted = recipes.insertIfAbsent(authorId, clientDraftId, now) == 1;
        Recipe recipe = recipes.findByAuthorIdAndClientDraftId(authorId, clientDraftId).orElseThrow();
        if (inserted) {
            history.save(new RecipeStatusHistory(recipe.getId(), null, RecipeStatus.DRAFT, authorId, now));
        }
        return new Created(documents.toDto(recipe), inserted);
    }

    @Transactional
    public RecipeDraftDto submit(long recipeId, long authorId, int version) {
        Recipe recipe = owned(recipeId, authorId);
        if (recipe.getStatus() == RecipeStatus.PENDING) {
            return documents.toDto(recipe);
        }
        // DRAFT → PENDING (submit) and REVISION_REQUESTED → PENDING (resubmit), FR-023
        RecipeStatus from = recipe.getStatus();
        if (!from.editableByAuthor()) {
            throw RecipeException.invalidTransition();
        }
        Stored stored = documents.load(recipe);
        if (version != recipe.getVersion()) {
            throw RecipeException.versionConflict(documents.toDto(recipe, stored));
        }
        List<IssueDto> issues = documents.issues(stored);
        if (RecipeValidator.blocksSubmit(issues)) {
            throw RecipeException.incomplete(issues);
        }
        Instant now = clock.instant();
        checkSubmitLimit(authorId, now);
        recipe.markSubmitted(now);
        history.save(new RecipeStatusHistory(recipe.getId(), from, RecipeStatus.PENDING, authorId, now));
        recipes.saveAndFlush(recipe);
        return documents.toDto(recipe, stored);
    }

    /** PENDING → DRAFT so the author can edit again (AS 3.4); idempotent when already DRAFT. */
    @Transactional
    public RecipeDraftDto withdraw(long recipeId, long authorId) {
        Recipe recipe = owned(recipeId, authorId);
        if (recipe.getStatus() == RecipeStatus.DRAFT) {
            return documents.toDto(recipe);
        }
        if (recipe.getStatus() != RecipeStatus.PENDING) {
            throw RecipeException.invalidTransition();
        }
        Instant now = clock.instant();
        recipe.markWithdrawn(now);
        history.save(new RecipeStatusHistory(recipe.getId(), RecipeStatus.PENDING, RecipeStatus.DRAFT, authorId, now));
        recipes.saveAndFlush(recipe);
        return documents.toDto(recipe);
    }

    private void checkSubmitLimit(long authorId, Instant now) {
        Instant windowStart = now.minus(SUBMIT_WINDOW);
        long recent = history.countByActorIdAndToStatusAndCreatedAtAfter(authorId, RecipeStatus.PENDING, windowStart);
        if (recent >= SUBMIT_LIMIT) {
            Instant retryAt = history
                    .findFirstByActorIdAndToStatusAndCreatedAtAfterOrderByCreatedAtAsc(authorId, RecipeStatus.PENDING,
                            windowStart)
                    .map(oldest -> oldest.getCreatedAt().plus(SUBMIT_WINDOW))
                    .orElse(now.plus(SUBMIT_WINDOW));
            throw RecipeException.submitLimit(retryAt);
        }
    }

    private Recipe owned(long recipeId, long authorId) {
        return recipes.findById(recipeId).filter(r -> r.isAuthoredBy(authorId)).orElseThrow(RecipeException::notFound);
    }
}
