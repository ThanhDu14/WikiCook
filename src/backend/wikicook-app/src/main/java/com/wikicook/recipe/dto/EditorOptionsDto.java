package com.wikicook.recipe.dto;

import java.util.List;

/** Lookup lists of the wizard (contract {@code EditorOptions}); active rows only. */
public record EditorOptionsDto(
        List<LookupOptionDto> cuisines,
        List<LookupOptionDto> categories,
        List<LookupOptionDto> methods,
        List<LookupOptionDto> tags,
        List<LookupOptionDto> equipment,
        List<UnitOptionDto> units) {

    /** Contract {@code LookupOption}. */
    public record LookupOptionDto(long id, String slug, String name) {
    }

    /** Contract {@code UnitOption}; {@code requiresQuantity = false} means the quantity may be empty ("vừa đủ"). */
    public record UnitOptionDto(long id, String code, String name, boolean requiresQuantity) {
    }
}
