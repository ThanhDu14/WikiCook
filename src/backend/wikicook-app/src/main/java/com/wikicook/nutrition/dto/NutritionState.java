package com.wikicook.nutrition.dto;

/** What a reader sees (data-model.md section 4): a failed or hidden estimate is {@code NO_DATA}, without a reason. */
public enum NutritionState {
    CALCULATING,
    NO_DATA,
    AVAILABLE
}
