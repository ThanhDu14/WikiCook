package com.wikicook.common.event;

/** Fired when a {@code PUBLISHED} recipe transitions to {@code ARCHIVED} via report takedown or author ban. */
public record RecipeArchivedEvent(long recipeId) {
}
