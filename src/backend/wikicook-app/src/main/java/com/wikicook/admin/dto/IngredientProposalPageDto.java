package com.wikicook.admin.dto;

import java.util.List;

public record IngredientProposalPageDto(
        List<IngredientProposalItemDto> items,
        long totalElements,
        int totalPages,
        int page,
        int size) {
}
