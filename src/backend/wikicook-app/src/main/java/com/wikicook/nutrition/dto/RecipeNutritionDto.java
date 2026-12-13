package com.wikicook.nutrition.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.wikicook.nutrition.domain.DietLabel;
import java.time.Instant;
import java.util.List;

/**
 * {@code RecipeNutrition} of contracts/openapi.yaml: the public read of an estimate (FR-014, FR-015). Numbers are per
 * serving and only set when {@code AVAILABLE}. There is deliberately no field for the failure or the hide reason
 * (US1-4, US7-4).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record RecipeNutritionDto(
        long recipeId,
        NutritionState state,
        boolean lowConfidence,
        Integer servings,
        Integer kcal,
        Integer proteinG,
        Integer carbsG,
        Integer fatG,
        List<DietLabel> dietLabels,
        Excluded excluded,
        Instant computedAt) {

    public RecipeNutritionDto {
        dietLabels = List.copyOf(dietLabels);
    }

    /** Ingredients left out of the estimate (FR-012, FR-013); empty unless {@code AVAILABLE}. */
    public record Excluded(List<String> toTaste, List<String> optional) {

        public static final Excluded NONE = new Excluded(List.of(), List.of());

        public Excluded {
            toTaste = toTaste == null ? List.of() : List.copyOf(toTaste);
            optional = optional == null ? List.of() : List.copyOf(optional);
        }
    }

    /** No numbers, labels or exclusions: {@code NO_DATA} or {@code CALCULATING}. */
    public static RecipeNutritionDto empty(long recipeId, NutritionState state, Integer servings) {
        return new RecipeNutritionDto(recipeId, state, false, servings, null, null, null, null, List.of(),
                Excluded.NONE, null);
    }
}
