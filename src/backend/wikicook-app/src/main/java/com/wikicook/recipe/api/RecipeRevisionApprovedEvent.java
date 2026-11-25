package com.wikicook.recipe.api;

/**
 * A revision of a published recipe was approved (090 contracts/integration.md 2).
 *
 * @param ingredientsOrServingsChanged a hint only: listeners may skip early when {@code false}, but the nutrition
 *                                     module decides on its own fingerprint (research R5)
 */
public record RecipeRevisionApprovedEvent(long recipeId, boolean ingredientsOrServingsChanged) {
}
