package com.wikicook.admin.dto;

import java.util.List;

public record TaxonomyPageDto(
        List<TaxonomyItemDto> items,
        long totalElements,
        int totalPages,
        int page,
        int size) {
}
