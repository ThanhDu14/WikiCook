package com.wikicook.recipe.domain;

/** {@code recipes.status} (data-model 4). */
public enum RecipeStatus {
    DRAFT, PENDING, PUBLISHED, REJECTED, REVISION_REQUESTED, ARCHIVED;

    /** The author may save the wizard document only in these states (FR-026, AS 3.5). */
    public boolean editableByAuthor() {
        return this == DRAFT || this == REVISION_REQUESTED;
    }
}
