package com.wikicook.collection.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

/**
 * What an unsave removed, and the body of Undo (FR-008).
 *
 * @param savedAt null: the recipe was not saved, there is nothing to undo
 */
public record UnsaveSnapshot(long recipeId, Instant savedAt, @NotNull @Size(max = 50) List<@Valid Membership> memberships) {

    public record Membership(@NotNull Long collectionId, @NotNull Instant addedAt) {
    }
}
