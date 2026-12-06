package com.wikicook.admin.dto;

import java.time.Instant;
import java.util.List;

public record IngredientProposalItemDto(
        long id,
        String proposedName,
        NearestIngredientMatchDto nearestMatch,
        List<ReferencingRecipeDto> recipes,
        Long proposerId,
        String proposerDisplayName,
        Instant createdAt) {

    public record NearestIngredientMatchDto(
            long id,
            String name,
            double similarity) {
    }

    public record ReferencingRecipeDto(
            long id,
            String title,
            String status) {
    }
}
