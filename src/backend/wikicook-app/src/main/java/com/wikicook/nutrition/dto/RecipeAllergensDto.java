package com.wikicook.nutrition.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

/**
 * {@code RecipeAllergens} of contracts/openapi.yaml: from the ingredient catalogue, never from the AI (FR-017).
 * {@code inMyProfile} is left out for a guest and set for a signed-in reader (FR-018).
 */
public record RecipeAllergensDto(long recipeId, List<Item> allergens) {

    public RecipeAllergensDto {
        allergens = List.copyOf(allergens);
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Item(String code, String name, Boolean inMyProfile) {
    }
}
