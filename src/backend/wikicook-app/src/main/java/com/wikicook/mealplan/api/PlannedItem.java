package com.wikicook.mealplan.api;

import com.wikicook.mealplan.domain.Meal;
import java.time.DayOfWeek;

/** A dish already planned in the week, with its meal: the AI planner ranks against it (031 FR-034, FR-035). */
public record PlannedItem(DayOfWeek day, Meal meal, long recipeId) {
}
