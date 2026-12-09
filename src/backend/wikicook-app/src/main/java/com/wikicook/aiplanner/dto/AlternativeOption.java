package com.wikicook.aiplanner.dto;

import com.wikicook.mealplan.domain.DietType;

/** One ranked alternative of a draft meal (openapi {@code AlternativeOption}, FR-039). */
public record AlternativeOption(long recipeId, String recipeName, String coverImageUrl, Integer totalTimeMinutes,
                                String cuisineName, DietType dietType) {
}
