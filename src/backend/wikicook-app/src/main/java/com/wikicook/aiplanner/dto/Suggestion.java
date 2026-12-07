package com.wikicook.aiplanner.dto;

import java.time.DayOfWeek;

/**
 * One "Gợi ý cho bạn" of a slot (openapi {@code Suggestion}, FR-035).
 *
 * @param reason               e.g. "Món sáng · Việt Nam · 20 phút · dùng chung thịt bò với Thứ Hai"
 * @param sharedIngredientName a main ingredient shared with another dish of the week, not the one being replaced
 * @param sharedWithDay        the day of that dish nearest to the slot; {@code null} without a shared ingredient
 */
public record Suggestion(long recipeId, String title, String coverImageUrl, Integer totalTimeMinutes,
                         String cuisineName, String reason, String sharedIngredientName, DayOfWeek sharedWithDay) {
}
