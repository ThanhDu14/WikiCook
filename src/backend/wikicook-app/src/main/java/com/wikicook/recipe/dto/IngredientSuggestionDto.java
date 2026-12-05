package com.wikicook.recipe.dto;

import java.util.List;

/** Contract {@code IngredientSuggestion}; {@code proposed = true} is the caller's own proposal awaiting approval. */
public record IngredientSuggestionDto(long id, String name, boolean proposed) {

    /** Response body of {@code GET /ingredients/suggest}. */
    public record Page(List<IngredientSuggestionDto> items) {
    }
}
