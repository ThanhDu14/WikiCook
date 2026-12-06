package com.wikicook.admin.dto;

import java.math.BigDecimal;

public record PopularRecipeRowDto(
        long recipeId,
        String title,
        int reviewCount,
        BigDecimal ratingAvg,
        int viewCount) {
}
