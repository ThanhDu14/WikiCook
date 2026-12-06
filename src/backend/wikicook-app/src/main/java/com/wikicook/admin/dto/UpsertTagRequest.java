package com.wikicook.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpsertTagRequest(
        @NotBlank @Size(max = 60) String name,
        @NotBlank @Pattern(regexp = "TAG|EQUIPMENT|METHOD") String kind,
        @Min(0) @Max(32767) Integer position,
        Boolean active) {
}
