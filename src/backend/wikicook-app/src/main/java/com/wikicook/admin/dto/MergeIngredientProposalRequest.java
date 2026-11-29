package com.wikicook.admin.dto;

import jakarta.validation.constraints.NotNull;

public record MergeIngredientProposalRequest(
        @NotNull Long targetIngredientId) {
}
