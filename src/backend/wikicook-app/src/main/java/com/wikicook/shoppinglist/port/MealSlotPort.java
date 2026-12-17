package com.wikicook.shoppinglist.port;

import com.wikicook.shoppinglist.dto.MealSlotDto;
import java.util.Collection;
import java.util.Map;

/** Where a dish of the weekly plan sits (day, meal, servings), to group the list by day and by dish. */
public interface MealSlotPort {

    /** Meal plan item id → its slot, only for the items that still exist. */
    Map<Long, MealSlotDto> findSlots(Collection<Long> mealPlanItemIds);
}
