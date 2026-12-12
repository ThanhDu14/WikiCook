package com.wikicook.nutrition.service;

import com.wikicook.mealplan.port.DayNutrition;
import com.wikicook.mealplan.port.DayNutritionPort;
import com.wikicook.nutrition.api.NutritionVisibilitySql;
import java.time.DayOfWeek;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * The planner's calories per person and day (030 FR-032, contracts/integration.md 3.1), replacing 030's empty default:
 * one query for the whole week, displayable estimates only (research R12), each occurrence of a dish counted. A day
 * where no dish has a figure is left out, so 030 shows "Chưa có số liệu dinh dưỡng" (US6-5).
 */
@Component
public class NutritionDayTotals implements DayNutritionPort {

    private final NamedParameterJdbcTemplate jdbc;

    public NutritionDayTotals(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Map<DayOfWeek, DayNutrition> totals(Map<DayOfWeek, List<Long>> recipeIdsByDay) {
        Map<Long, Integer> kcal = kcalOf(recipeIdsByDay.values().stream().flatMap(Collection::stream)
                .distinct().toList());
        Map<DayOfWeek, DayNutrition> totals = new EnumMap<>(DayOfWeek.class);
        recipeIdsByDay.forEach((day, ids) -> {
            int sum = 0;
            int included = 0;
            for (Long id : ids) {
                Integer value = kcal.get(id);
                if (value != null) {
                    sum += value;
                    included++;
                }
            }
            if (included > 0) {
                totals.put(day, new DayNutrition(sum, included, ids.size() - included));
            }
        });
        return totals;
    }

    private Map<Long, Integer> kcalOf(List<Long> recipeIds) {
        Map<Long, Integer> kcal = new HashMap<>();
        if (recipeIds.isEmpty()) {
            return kcal;
        }
        jdbc.query("SELECT n.recipe_id, n.kcal FROM recipes r JOIN recipe_nutrition n ON n.recipe_id = r.id"
                        + " WHERE r.id IN (:ids) AND " + NutritionVisibilitySql.visible("r", "n"),
                new MapSqlParameterSource("ids", recipeIds),
                rs -> {
                    kcal.put(rs.getLong(1), rs.getInt(2));
                });
        return kcal;
    }
}
