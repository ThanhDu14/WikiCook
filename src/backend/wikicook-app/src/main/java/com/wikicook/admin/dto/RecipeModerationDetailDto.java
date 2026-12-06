package com.wikicook.admin.dto;

import java.time.Instant;
import java.util.List;

public record RecipeModerationDetailDto(
        long id,
        String title,
        String description,
        Long authorId,
        String authorDisplayName,
        String cuisineName,
        String categoryName,
        String difficulty,
        Integer prepTimeMinutes,
        Integer cookTimeMinutes,
        Integer servings,
        String videoUrl,
        String coverImageUrl,
        List<IngredientLineDto> ingredients,
        List<StepDetailDto> steps,
        List<String> tags,
        int version,
        Instant submittedAt,
        int submissionCount,
        String previousModeratorMessage,
        Long pendingRevisionId,
        Integer pendingRevisionVersion,
        List<RevisionDiffItemDto> revisionDiffs,
        boolean ownSubmission) {

    public record IngredientLineDto(
            long ingredientId,
            String ingredientName,
            String ingredientStatus,
            String groupName,
            String quantityText,
            String unitName,
            String note,
            boolean optional) {
    }

    public record StepDetailDto(
            int position,
            String title,
            String content,
            Integer timerSeconds,
            List<String> imageUrls) {
    }

    public record RevisionDiffItemDto(
            String changeType,
            String summary) {
    }
}
