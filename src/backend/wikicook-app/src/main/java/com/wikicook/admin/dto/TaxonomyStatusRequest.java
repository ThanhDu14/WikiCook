package com.wikicook.admin.dto;

import jakarta.validation.constraints.NotNull;

public record TaxonomyStatusRequest(
        @NotNull Boolean active) {
}
