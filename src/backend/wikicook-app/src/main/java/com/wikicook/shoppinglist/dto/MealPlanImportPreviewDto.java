package com.wikicook.shoppinglist.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Answer of {@code GET /api/v1/shopping-lists/import/meal-plan/preview} (US2 FR-004, Q10, integration.md 3.2): the
 * dishes of the week the import would use, each with its unscaled ingredients, so the user reviews and deselects
 * ingredients and changes servings before confirming. Built from the same handoff as the import itself.
 */
public record MealPlanImportPreviewDto(
    LocalDate weekStart,
    int skippedUnavailable,
    List<Dish> dishes
) {

    /** {@code servings} is the planned serving count; {@code baseServings} the recipe's, the quantities' basis. */
    public record Dish(
        Long mealPlanItemId,
        Long recipeId,
        String recipeTitle,
        BigDecimal baseServings,
        BigDecimal servings,
        List<Ingredient> ingredients
    ) {}

    /** {@code quantity} is null for a qualitative amount ("vừa đủ"). */
    public record Ingredient(Long ingredientId, String name, BigDecimal quantity, String unit) {}
}
