package com.wikicook.recipe.dto;

import com.wikicook.recipe.domain.RecipeStatus;
import com.wikicook.recipe.domain.VideoPlatform;
import com.wikicook.recipe.dto.RecipeDraftInput.GeneralInput;
import com.wikicook.recipe.dto.RecipeDraftInput.StepInput;
import java.time.Instant;
import java.util.List;

/**
 * The author's editable copy (contract {@code RecipeDraft}): the document as saved, plus {@code issues} = what still
 * blocks "Gửi duyệt" (FR-012). Proposed rows come back with their catalogue {@code ingredientId} and
 * {@code proposed = true} (research R6).
 */
public record RecipeDraftDto(
        long id,
        RecipeStatus status,
        int version,
        int lastWizardStep,
        String coverImageUrl,
        GeneralInput general,
        List<IngredientRowDto> ingredients,
        List<Long> equipmentIds,
        List<StepInput> steps,
        VideoDto video,
        List<IssueDto> issues,
        Instant updatedAt) {

    /** Contract {@code IngredientRow}. */
    public record IngredientRowDto(
            String groupName,
            Long ingredientId,
            String proposedName,
            String quantityText,
            Long unitId,
            String note,
            boolean optional,
            String ingredientName,
            boolean proposed) {
    }

    public record VideoDto(String url, VideoPlatform platform) {
    }
}
