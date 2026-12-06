package com.wikicook.admin.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record ReorderFeaturedRecipesRequest(
        @NotEmpty @Size(max = 10) List<@NotNull Long> orderedRecipeIds) {
}
