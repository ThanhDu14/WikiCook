package com.wikicook.nutrition.service;

import java.math.BigDecimal;

/**
 * The fields of one {@code recipe_ingredients} row that decide the estimate (research R5). The name is left out on
 * purpose: fixing the spelling of an ingredient must not call the AI again (FR-008).
 *
 * @param quantity {@code null} when the recipe gives none ("vừa ăn")
 */
public record IngredientLine(long ingredientId, BigDecimal quantity, long unitId, boolean optional, int position) {
}
