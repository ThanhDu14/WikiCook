package com.wikicook.admin.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record DashboardMetricsDto(
        long publishedRecipes,
        long publishedRecipesThisWeek,
        long pendingRecipes,
        Instant oldestPendingSubmittedAt,
        long totalUsers,
        long newUsersThisWeek,
        long openReports,
        long activeUsers7d,
        long totalReviewsAndCooksnaps,
        BigDecimal platformAverageRating,
        long proposedIngredients,
        List<PopularRecipeRowDto> popularRecipes) {
}
