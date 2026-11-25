package com.wikicook.recipe.api;

/**
 * A recipe became PUBLISHED: first approval, or restored from ARCHIVED (090 contracts/integration.md 2). Published
 * inside the transaction that changes the status; listeners that start background work use
 * {@code @TransactionalEventListener(phase = AFTER_COMMIT)}, so a rollback starts nothing.
 */
public record RecipePublishedEvent(long recipeId) {
}
