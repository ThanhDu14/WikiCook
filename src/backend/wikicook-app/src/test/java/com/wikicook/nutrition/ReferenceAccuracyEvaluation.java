package com.wikicook.nutrition;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.wikicook.common.event.RecipePublishedEvent;
import com.wikicook.nutrition.domain.NutritionStatus;
import com.wikicook.nutrition.domain.RecipeNutrition;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.support.AbstractPostgresIT;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * T072 / SC-006: accuracy of the live AI on 20 common Vietnamese dishes. Passes when at least 16 of the 20 estimates
 * per serving are within ±25 % of the reference computed from "Bảng thành phần thực phẩm Việt Nam" (Viện Dinh dưỡng).
 *
 * <p>Not part of the build: it calls the real provider and spends the daily quota. Run it on purpose with
 * {@code WIKICOOK_AI_API_KEY=… mvn -pl wikicook-app -am verify -Dnutrition.eval=true
 * -Dit.test=ReferenceAccuracyEvaluation} (its name does not end in IT, so a normal build never picks it up). The result
 * table is written to docs/test/090-nutrition-accuracy.md. Rows of reference-dishes.csv without a reference value are
 * reported as not evaluated and make the run fail, so an incomplete reference set never passes SC-006.
 */
@EnabledIfSystemProperty(named = "nutrition.eval", matches = "true")
@SpringBootTest(properties = {
        "wikicook.ai.mode=live",
        "wikicook.ai.nutrition.min-interval=5s",
        "wikicook.ai.daily-cap.total=200"})
class ReferenceAccuracyEvaluation extends AbstractPostgresIT {

    private static final double TOLERANCE = 0.25;
    private static final int REQUIRED = 16;
    private static final Path REPORT = Path.of("../../../docs/test/090-nutrition-accuracy.md");

    private record Dish(String name, int servings, List<String[]> ingredients, Integer referenceKcal, String source) {
    }

    private record Outcome(Dish dish, Integer estimatedKcal, String status) {
        boolean within() {
            return dish.referenceKcal() != null && estimatedKcal != null
                    && Math.abs(estimatedKcal - dish.referenceKcal()) <= TOLERANCE * dish.referenceKcal();
        }
    }

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    ApplicationEventPublisher events;

    @Autowired
    TransactionTemplate transaction;

    @Autowired
    RecipeNutritionRepository rows;

    private static List<Dish> dishes() throws IOException {
        List<Dish> result = new ArrayList<>();
        try (InputStream in = ReferenceAccuracyEvaluation.class.getResourceAsStream("/nutrition/reference-dishes.csv")) {
            for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                String[] cols = line.split(";", -1);
                List<String[]> ingredients = new ArrayList<>();
                for (String part : cols[2].split("\\|")) {
                    ingredients.add(part.split(":"));
                }
                Integer reference = cols[3].isBlank() ? null : Integer.valueOf(cols[3].strip());
                result.add(new Dish(cols[0], Integer.parseInt(cols[1]), ingredients, reference, cols[4]));
            }
        }
        return result;
    }

    private long create(NutritionSeed seed, Dish dish) {
        List<NutritionSeed.Line> lines = new ArrayList<>();
        for (String[] ingredient : dish.ingredients()) {
            lines.add(seed.line(seed.ingredient(ingredient[0], "OTHER"), ingredient[1], seed.gram));
        }
        return seed.recipe(dish.name(), "PUBLISHED", dish.servings(), lines.toArray(NutritionSeed.Line[]::new));
    }

    @Test
    void atLeast16Of20DishesAreWithin25Percent() throws IOException {
        NutritionSeed seed = new NutritionSeed(jdbc);
        List<Outcome> outcomes = new ArrayList<>();
        for (Dish dish : dishes()) {
            long id = create(seed, dish);
            transaction.executeWithoutResult(status -> events.publishEvent(new RecipePublishedEvent(id)));
            await().atMost(Duration.ofMinutes(2)).until(() -> rows.findById(id).map(RecipeNutrition::status)
                    .filter(s -> s != NutritionStatus.CALCULATING).isPresent());
            RecipeNutrition row = rows.findById(id).orElseThrow();
            outcomes.add(new Outcome(dish, row.kcal(), row.status() + (row.lastError() == null ? ""
                    : " " + row.lastError())));
        }
        long within = outcomes.stream().filter(Outcome::within).count();
        long evaluated = outcomes.stream().filter(o -> o.dish().referenceKcal() != null).count();
        writeReport(outcomes, within, evaluated);

        assertThat(evaluated).as("dishes with a reference value").isEqualTo(outcomes.size());
        assertThat(within).as("dishes within ±25 %%").isGreaterThanOrEqualTo(REQUIRED);
    }

    private static void writeReport(List<Outcome> outcomes, long within, long evaluated) throws IOException {
        StringBuilder md = new StringBuilder("""
                # 090 Nutrition: accuracy against the reference dishes (T072, SC-006)

                *Generated by `ReferenceAccuracyEvaluation` on %s with the live provider.*

                | Dish | Servings | Reference kcal/serving | AI kcal/serving | Status | Within ±25 %% | Source |
                |---|---|---|---|---|---|---|
                """.formatted(LocalDate.now()));
        for (Outcome o : outcomes) {
            md.append("| %s | %d | %s | %s | %s | %s | %s |%n".formatted(o.dish().name(), o.dish().servings(),
                    o.dish().referenceKcal() == null ? "not set" : o.dish().referenceKcal(),
                    o.estimatedKcal() == null ? "–" : o.estimatedKcal(), o.status(),
                    o.dish().referenceKcal() == null ? "not evaluated" : (o.within() ? "yes" : "no"),
                    o.dish().source().isBlank() ? "–" : o.dish().source()));
        }
        md.append("%nResult: %d of %d evaluated dishes within ±25 %% (SC-006 needs ≥ %d of 20).%n"
                .formatted(within, evaluated, REQUIRED));
        Files.writeString(REPORT, md.toString());
    }
}
