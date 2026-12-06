package com.wikicook.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpsertCategoryOrCuisineRequest(
        @NotBlank @Size(max = 60) String name,
        @Min(0) @Max(32767) Integer position,
        Boolean active) {
}
