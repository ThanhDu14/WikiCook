package com.wikicook.shoppinglist.dto;

import java.time.LocalDate;

/** Day and meal of a dish of the weekly plan; {@code dayOfWeek} 1 = Monday … 7 = Sunday, {@code meal} BREAKFAST/LUNCH/DINNER. */
public record MealSlotDto(LocalDate date, int dayOfWeek, String meal, int servings) {}
