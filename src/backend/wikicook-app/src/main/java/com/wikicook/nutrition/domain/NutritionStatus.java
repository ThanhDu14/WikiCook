package com.wikicook.nutrition.domain;

/** {@code recipe_nutrition.status} (data-model.md section 4). No row at all means "no data". */
public enum NutritionStatus {
    CALCULATING,
    AVAILABLE,
    FAILED
}
