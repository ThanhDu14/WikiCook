package com.wikicook.recipe.repository;

import com.wikicook.recipe.domain.RecipeStatus;
import com.wikicook.recipe.domain.RecipeStatusHistory;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Append-only status trail (FR-029); also the source of the submit limit (FR-030). */
public interface RecipeStatusHistoryRepository extends JpaRepository<RecipeStatusHistory, Long> {

    List<RecipeStatusHistory> findByRecipeIdOrderByCreatedAtAscIdAsc(Long recipeId);

    long countByActorIdAndToStatusAndCreatedAtAfter(Long actorId, RecipeStatus toStatus, Instant after);

    /** The oldest row inside the window: the limit frees up 24 h after it (retryAt). */
    Optional<RecipeStatusHistory> findFirstByActorIdAndToStatusAndCreatedAtAfterOrderByCreatedAtAsc(
            Long actorId, RecipeStatus toStatus, Instant after);
}
