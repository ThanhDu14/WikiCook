package com.wikicook.admin.dto;

import com.wikicook.admin.domain.TaxonomyKind;
import java.time.Instant;
import java.util.List;

public record TaxonomyItemDto(
        long id,
        TaxonomyKind taxonomyKind,
        String name,
        String slug,
        String subKind,
        Long aisleCategoryId,
        String aisleCategoryName,
        List<AllergenChipDto> allergens,
        long publishedRecipeCount,
        long totalReferenceCount,
        boolean active,
        int position,
        Instant updatedAt) {
}
