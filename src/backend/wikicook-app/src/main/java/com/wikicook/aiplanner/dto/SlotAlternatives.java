package com.wikicook.aiplanner.dto;

import com.wikicook.mealplan.domain.Meal;
import java.time.DayOfWeek;
import java.util.List;

/** Ranked alternatives of one draft meal, best first (openapi {@code SlotAlternatives}, research R15). */
public record SlotAlternatives(DayOfWeek day, Meal meal, List<AlternativeOption> options) {

    public SlotAlternatives {
        options = List.copyOf(options);
    }
}
