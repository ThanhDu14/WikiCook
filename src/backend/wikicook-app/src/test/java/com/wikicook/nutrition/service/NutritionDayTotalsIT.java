package com.wikicook.nutrition.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.mealplan.port.DayNutrition;
import com.wikicook.mealplan.port.DayNutritionPort;
import com.wikicook.nutrition.NutritionSeed;
import com.wikicook.nutrition.domain.EstimateValues;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.support.AbstractPostgresIT;
import java.time.DayOfWeek;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * T055: the planner's day totals (030 FR-032) count displayable estimates only, each occurrence of a dish once
 * (US6-3, US6-4, US6-5, US7-4). A day where no dish has data is left out, as the port says, so 030 shows
 * "Chưa có số liệu dinh dưỡng".
 */
@SpringBootTest(properties = "wikicook.ai.nutrition.worker-enabled=false")
class NutritionDayTotalsIT extends AbstractPostgresIT {

    private static final String FP = "d".repeat(64);

    @Autowired
    DayNutritionPort port;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    RecipeNutritionRepository rows;

    private NutritionSeed seed;

    @BeforeEach
    void setUp() {
        seed = new NutritionSeed(jdbc);
    }

    private long estimated(int kcal) {
        long id = seed.recipeA();
        rows.upsertCalculating(id, FP);
        rows.writeResultIfFingerprint(id, FP, new EstimateValues(kcal, 20, 40, 10, List.of(), false, "{}"),
                Instant.now());
        return id;
    }

    private long failed() {
        long id = seed.recipeA();
        rows.upsertCalculating(id, FP);
        rows.markFailedIfFingerprint(id, FP, FailureReason.AI_ERROR);
        return id;
    }

    @Test
    void replacesTheEmptyDefaultOf030() {
        assertThat(port).isInstanceOf(NutritionDayTotals.class);
    }

    @Test
    void sumsTheDishesWithDataAndCountsTheOthers() { // US6-3, US6-4
        long a = estimated(520);
        long b = estimated(310);
        long x = failed();

        Map<DayOfWeek, DayNutrition> totals = port.totals(Map.of(DayOfWeek.MONDAY, List.of(a, b, x)));

        assertThat(totals).containsEntry(DayOfWeek.MONDAY, new DayNutrition(830, 2, 1));
    }

    @Test
    void aDishTwiceInADayCountsTwiceAndHiddenOrMissingRowsAreMissing() { // US7-4
        long a = estimated(400);
        long hidden = estimated(900);
        jdbc.update("UPDATE recipe_nutrition SET is_hidden = true, hidden_reason = 'sai' WHERE recipe_id = ?", hidden);
        long noRow = seed.recipeA();

        Map<DayOfWeek, DayNutrition> totals = port.totals(Map.of(
                DayOfWeek.TUESDAY, List.of(a, a, hidden, noRow),
                DayOfWeek.WEDNESDAY, List.of(a)));

        assertThat(totals).containsEntry(DayOfWeek.TUESDAY, new DayNutrition(800, 2, 2))
                .containsEntry(DayOfWeek.WEDNESDAY, new DayNutrition(400, 1, 0));
    }

    @Test
    void aDayWithoutAnyFigureIsLeftOut() { // US6-5
        long x = failed();
        long a = estimated(450);

        Map<DayOfWeek, DayNutrition> totals = port.totals(Map.of(
                DayOfWeek.THURSDAY, List.of(x),
                DayOfWeek.FRIDAY, List.of(a)));

        assertThat(totals).doesNotContainKey(DayOfWeek.THURSDAY).containsKey(DayOfWeek.FRIDAY);
    }
}
