package com.wikicook.admin.dto;

import java.util.List;

public record TaxonomyLookupsDto(
        List<AllergenChipDto> allergens,
        List<AisleCategoryOptionDto> aisleCategories) {

    public record AisleCategoryOptionDto(
            long id,
            String code,
            String nameVi) {
    }
}
