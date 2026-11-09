package com.wikicook.recipe.dto;

import com.wikicook.recipe.domain.RecipeStatus;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/** Response of {@code GET /me/recipes}: one page plus the count per status for the tab badges (FR-031). */
public record MyRecipesPageDto(List<MyRecipeCardDto> items, int page, int totalPages, Map<RecipeStatus, Long> counts) {

    /** Contract {@code MyRecipeCard}; {@code title = null} is an untitled draft. */
    public record MyRecipeCardDto(long id, String title, String coverImageUrl, RecipeStatus status, Instant updatedAt,
                                  int lastWizardStep, String lastMessage) {
    }
}
