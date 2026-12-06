package com.wikicook.common.event;

import java.util.List;

/** Scraped recipes were imported as PUBLISHED in one transaction (090 contracts/integration.md 2, FR-001). */
public record RecipesImportedEvent(List<Long> recipeIds) {

    public RecipesImportedEvent {
        recipeIds = List.copyOf(recipeIds);
    }
}
