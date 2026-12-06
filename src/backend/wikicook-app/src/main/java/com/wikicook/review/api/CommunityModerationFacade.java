package com.wikicook.review.api;

import java.time.Instant;
import java.util.Optional;

/**
 * Cross-module moderation facade exposed by {@code com.wikicook.review} to {@code com.wikicook.admin}
 * ({@code UC-100-02 «include» UC-070-08}, {@code [OQ-070-18]}, {@code contracts/integration.md} §3.1).
 *
 * <p>Encapsulates review and Cooksnap visibility transitions, post-commit image cleanup, and lock-free
 * {@code rating_avg}/{@code review_count} recalculation without incrementing {@code recipes.version}.
 */
public interface CommunityModerationFacade {

    Optional<ReviewSnapshot> findReviewSnapshot(long reviewId);

    Optional<CooksnapSnapshot> findCooksnapSnapshot(long cooksnapId);

    /** Sets review (and child cooksnaps) to {@code HIDDEN}, locks recipe {@code FOR UPDATE}, recalculates stats without bumping {@code recipes.version}. */
    void hideReview(long reviewId);

    /** Sets review (and child cooksnaps) to {@code VISIBLE}, locks recipe {@code FOR UPDATE}, recalculates stats without bumping {@code recipes.version}. */
    void restoreReview(long reviewId);

    /** Hard-deletes review, locks recipe {@code FOR UPDATE}, recalculates stats without bumping {@code recipes.version}, and deletes files post-commit. */
    void deleteReviewByModeration(long reviewId);

    /** Sets Cooksnap status to {@code HIDDEN}; media endpoint immediately returns {@code 404}. */
    void hideCooksnap(long cooksnapId);

    /** Sets Cooksnap status to {@code VISIBLE}. */
    void restoreCooksnap(long cooksnapId);

    /** Hard-deletes Cooksnap row and deletes stored WebP + thumbnail files after transaction commit. */
    void deleteCooksnapByModeration(long cooksnapId);

    record ReviewSnapshot(
            long id,
            long recipeId,
            Long authorId,
            short rating,
            String comment,
            String substitutionTip,
            String status,
            Instant createdAt) {
    }

    record CooksnapSnapshot(
            long id,
            long recipeId,
            long reviewId,
            Long authorId,
            String storageKey,
            String caption,
            String status,
            Instant createdAt) {
    }
}
