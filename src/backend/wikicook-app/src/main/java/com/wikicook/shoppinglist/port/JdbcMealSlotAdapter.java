package com.wikicook.shoppinglist.port;

import com.wikicook.shoppinglist.dto.MealSlotDto;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

/** {@link MealSlotPort} over {@code meal_plan_items} and {@code meal_plans}: the date is week start + day − 1. */
@Component
public class JdbcMealSlotAdapter implements MealSlotPort {

    private final NamedParameterJdbcTemplate jdbc;

    public JdbcMealSlotAdapter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Map<Long, MealSlotDto> findSlots(Collection<Long> mealPlanItemIds) {
        Map<Long, MealSlotDto> slots = new LinkedHashMap<>();
        if (mealPlanItemIds.isEmpty()) {
            return slots;
        }
        jdbc.query("""
                SELECT i.id, i.day_of_week, i.meal, i.servings, p.week_start + (i.day_of_week - 1) AS plan_date
                  FROM meal_plan_items i
                  JOIN meal_plans p ON p.id = i.meal_plan_id
                 WHERE i.id IN (:ids)
                """, Map.of("ids", Set.copyOf(mealPlanItemIds)), rs -> {
            slots.put(rs.getLong("id"), new MealSlotDto(
                    rs.getObject("plan_date", java.time.LocalDate.class),
                    rs.getInt("day_of_week"),
                    rs.getString("meal"),
                    rs.getInt("servings")));
        });
        return slots;
    }
}
