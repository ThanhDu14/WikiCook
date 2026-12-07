package com.wikicook.common.event;

/** Fired when a pending revision on an already {@code PUBLISHED} recipe is approved (FR-018). */
public record RecipeRevisionApprovedEvent(long recipeId, boolean ingredientsOrServingsChanged) {
}
