package com.wikicook.common.event;

/** Fired when a recipe transitions to {@code PUBLISHED} upon initial moderation approval (FR-018). */
public record RecipePublishedEvent(long recipeId) {
}
