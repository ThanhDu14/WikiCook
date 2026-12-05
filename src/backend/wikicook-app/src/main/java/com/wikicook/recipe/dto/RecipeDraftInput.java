package com.wikicook.recipe.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * The whole wizard document sent by {@code PUT /recipes/{id}/draft} (contract {@code RecipeDraftInput}, research R1).
 * Bean Validation checks the shape; limits and lookups are checked by {@code RecipeValidator} so they come back as
 * {@code issues}. Array order is display order.
 */
public record RecipeDraftInput(
        @NotNull Integer version,
        @NotNull @Min(1) @Max(6) Integer lastWizardStep,
        @NotNull @Valid GeneralInput general,
        @NotNull List<@NotNull IngredientRowInput> ingredients,
        @NotNull List<@NotNull Long> equipmentIds,
        @NotNull List<@NotNull StepInput> steps,
        VideoInput video) {

    /** Step 1 fields; every one may be missing while drafting (FR-015). */
    public record GeneralInput(
            String title,
            String description,
            Long cuisineId,
            Long categoryId,
            List<@NotNull Long> methodIds,
            List<@NotNull Long> tagIds,
            com.wikicook.recipe.domain.Difficulty difficulty,
            Integer prepTimeMinutes,
            Integer cookTimeMinutes,
            Integer servings) {

        public List<Long> methodIds() {
            return methodIds == null ? List.of() : methodIds;
        }

        public List<Long> tagIds() {
            return tagIds == null ? List.of() : tagIds;
        }
    }

    /** Exactly one of {@code ingredientId} / {@code proposedName} (research R6). */
    public record IngredientRowInput(
            String groupName,
            Long ingredientId,
            String proposedName,
            String quantityText,
            Long unitId,
            String note,
            Boolean optional) {

        public boolean isOptional() {
            return Boolean.TRUE.equals(optional);
        }
    }

    public record StepInput(String content, Integer timerSeconds) {
    }

    public record VideoInput(String url) {
    }

    public String videoUrl() {
        return video == null ? null : video.url();
    }
}
