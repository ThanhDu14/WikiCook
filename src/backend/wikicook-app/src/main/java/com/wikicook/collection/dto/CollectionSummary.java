package com.wikicook.collection.dto;

import java.time.Instant;
import java.util.List;

/**
 * @param recipeCount includes items that are no longer available
 * @param full 1,000 items in "Đã lưu", 500 in a collection
 * @param containsRecipe set only when the list was asked for one recipe
 */
public record CollectionSummary(long id, String name, boolean isDefault, int recipeCount, int unavailableCount,
                                boolean full, Instant updatedAt, List<String> previewImageUrls,
                                Boolean containsRecipe) {
}
