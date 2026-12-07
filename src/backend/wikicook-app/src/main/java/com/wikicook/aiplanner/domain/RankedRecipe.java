package com.wikicook.aiplanner.domain;

import java.util.List;

/**
 * A recipe as {@code SlotReranker} sees it (research R15): what makes two dishes alike (category, main ingredients),
 * what the user may like (cuisine, rating, vector). Separate from {@link Candidate}, which feeds the prompt and does
 * not need ratings or vectors.
 *
 * @param mainIngredientIds   first five ingredients in recipe order
 * @param mainIngredientNames names of {@code mainIngredientIds}, same order
 * @param embedding           vector of the configured embedding model, or {@code null} when the recipe has none yet
 */
public record RankedRecipe(
        long recipeId,
        String title,
        Long cuisineId,
        String cuisineName,
        Long categoryId,
        List<Long> mainIngredientIds,
        List<String> mainIngredientNames,
        Integer totalTimeMinutes,
        double ratingAvg,
        int reviewCount,
        float[] embedding) {

    public RankedRecipe {
        mainIngredientIds = List.copyOf(mainIngredientIds);
        mainIngredientNames = List.copyOf(mainIngredientNames);
    }
}
