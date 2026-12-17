package com.wikicook.shoppinglist.dto;

import java.util.List;
import java.util.Map;

public record ShoppingListResponse(
    Long id,
    String title,
    String status,
    int totalItems,
    int checkedItems,
    int clearedItems,
    List<AisleGroupDto> aisleGroups,
    /** Recipe id → cover photo, for the recipes the items came from that have one. */
    Map<Long, String> recipeCovers,
    /** Meal plan item id → day and meal, for the items that came from the weekly plan. */
    Map<Long, MealSlotDto> mealSlots,
    java.time.Instant createdAt,
    /** When the list was archived; null while it is the active one. */
    java.time.Instant archivedAt
) {}
