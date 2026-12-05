package com.wikicook.admin.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record CandidateRecipeDto(
        long recipeId,
        String title,
        String authorDisplayName,
        BigDecimal ratingAvg,
        int reviewCount,
        Instant publishedAt) {
}
