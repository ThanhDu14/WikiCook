package com.wikicook.recipe.dto;

import jakarta.validation.constraints.NotNull;

/** Body of {@code POST /recipes/{id}/submit}: the version the author reviewed in step 6. */
public record SubmitRequest(@NotNull Integer version) {
}
