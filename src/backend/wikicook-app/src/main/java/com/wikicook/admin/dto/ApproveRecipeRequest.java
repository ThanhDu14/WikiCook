package com.wikicook.admin.dto;

import jakarta.validation.constraints.NotNull;

public record ApproveRecipeRequest(
        @NotNull Integer expectedVersion,
        Long revisionId,
        Integer expectedRevisionVersion) {
}
