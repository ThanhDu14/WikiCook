package com.wikicook.admin.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record FeaturedRecipeAdminItemDto(
        long recipeId,
        int position,
        String title,
        String authorDisplayName,
        String coverImageUrl,
        BigDecimal ratingAvg,
        int reviewCount,
        Instant publishedAt) {
}
