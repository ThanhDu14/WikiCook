package com.wikicook.nutrition.domain;

import java.time.Instant;
import java.util.List;

/**
 * One row of {@code recipe_nutrition} (data-model.md section 1, V303). Numbers are per serving; they are set only when
 * the status is {@code AVAILABLE} (or kept from an earlier result during an admin recalculation, research R10).
 *
 * @param excludedIngredients JSON text {@code {"toTaste": [...], "optional": [...]}}, or {@code null}
 */
public record RecipeNutrition(
        long recipeId,
        NutritionStatus status,
        Integer kcal,
        Integer proteinG,
        Integer carbsG,
        Integer fatG,
        List<DietLabel> dietLabels,
        boolean lowConfidence,
        String excludedIngredients,
        String inputFingerprint,
        FailureReason lastError,
        boolean hidden,
        String hiddenReason,
        Long hiddenBy,
        Instant computedAt,
        Instant createdAt,
        Instant updatedAt) {

    public RecipeNutrition {
        dietLabels = List.copyOf(dietLabels);
    }
}
