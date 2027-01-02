package com.wikicook.admin.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record PublishedRecipeItemDto(
        long recipeId,
        String title,
        Long authorId,
        String authorDisplayName,
        String cuisineName,
        String categoryName,
        BigDecimal ratingAvg,
        int reviewCount,
        int viewCount,
        Integer featuredPosition,
        int version,
        Instant publishedAt) {
}
