package com.wikicook.collection.dto;

import java.util.List;

public record CollectionRecipePage(CollectionSummary collection, List<CollectionRecipeItem> items, int page, int size,
                                   long totalItems, int totalPages) {
}
