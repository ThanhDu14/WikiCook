package com.wikicook.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RequestRevisionRequest(
        @NotNull Integer expectedVersion,
        Long revisionId,
        Integer expectedRevisionVersion,
        @NotBlank @Size(min = 10, max = 1000) String message) {
}
