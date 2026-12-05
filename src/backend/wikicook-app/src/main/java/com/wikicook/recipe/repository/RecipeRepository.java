package com.wikicook.recipe.repository;

import com.wikicook.recipe.domain.Recipe;
import com.wikicook.recipe.domain.RecipeStatus;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

/** Recipes as JPA entities; owner checks are done by the services (FR-002, NFR-004). */
public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    Optional<Recipe> findByAuthorIdAndClientDraftId(Long authorId, UUID clientDraftId);

    long countByAuthorIdAndStatus(Long authorId, RecipeStatus status);

    /**
     * Inserts an empty DRAFT unless this author already sent {@code clientDraftId}; safe when two creates race
     * (research R3). Returns 1 when a row was inserted, 0 when it existed.
     */
    @Modifying
    @Transactional
    @Query(value = """
            INSERT INTO recipes (author_id, client_draft_id, created_at, updated_at)
            VALUES (:authorId, :clientDraftId, :now, :now)
            ON CONFLICT (author_id, client_draft_id) WHERE client_draft_id IS NOT NULL DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(@Param("authorId") long authorId, @Param("clientDraftId") UUID clientDraftId,
                       @Param("now") Instant now);
}
