package com.wikicook.admin.dto;

import java.util.List;

public record PublishedRecipePageDto(
        List<PublishedRecipeItemDto> items,
        long totalElements,
        int totalPages,
        int page,
        int size) {
}

