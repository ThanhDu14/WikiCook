package com.wikicook.collection.dto;

import java.math.BigDecimal;
import java.time.Instant;

/** An unavailable item carries only the saved name: no photo, no card fields (FR-020). */
public record CollectionRecipeItem(long recipeId, boolean available, String title, Instant addedAt,
                                   String coverImageUrl, Integer totalTimeMinutes, String difficulty,
                                   BigDecimal ratingAvg, Integer reviewCount) {
}
