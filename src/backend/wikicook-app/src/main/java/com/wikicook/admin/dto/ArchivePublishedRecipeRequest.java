package com.wikicook.admin.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ArchivePublishedRecipeRequest(
        @NotNull Integer expectedVersion,
        @Size(max = 500) String reason) {
}
