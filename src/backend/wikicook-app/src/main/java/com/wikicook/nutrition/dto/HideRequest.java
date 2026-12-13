package com.wikicook.nutrition.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** {@code HideRequest} of contracts/openapi.yaml: the reason is required (FR-025). */
public record HideRequest(@NotBlank @Size(max = 300) String reason) {
}
