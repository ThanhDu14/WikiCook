package com.wikicook.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PinFeaturedRecipeRequest(
        @NotNull Long recipeId,
        @NotNull @Min(1) @Max(10) Integer position) {
}
