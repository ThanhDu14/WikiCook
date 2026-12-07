package com.wikicook.aiplanner.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.mealplan.domain.Meal;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.autoconfigure.validation.ValidationAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

/** {@code wikicook.ai-planner.meal-cutoffs}: 10:00 / 14:00 / 20:00 Vietnam time unless configured (research R12). */
class AiPlannerPropertiesTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ConfigurationPropertiesAutoConfiguration.class,
                    ValidationAutoConfiguration.class))
            .withUserConfiguration(AiPlannerConfig.class);

    @Test
    void defaults() {
        runner.run(context -> {
            AiPlannerProperties.MealCutoffs cutoffs = context.getBean(AiPlannerProperties.class).mealCutoffs();
            assertThat(cutoffs.of(Meal.BREAKFAST)).isEqualTo(LocalTime.of(10, 0));
            assertThat(cutoffs.of(Meal.LUNCH)).isEqualTo(LocalTime.of(14, 0));
            assertThat(cutoffs.of(Meal.DINNER)).isEqualTo(LocalTime.of(20, 0));
        });
    }

    @Test
    void configured() {
        runner.withPropertyValues("wikicook.ai-planner.meal-cutoffs.lunch=13:30").run(context ->
                assertThat(context.getBean(AiPlannerProperties.class).mealCutoffs().of(Meal.LUNCH))
                        .isEqualTo(LocalTime.of(13, 30)));
    }

    @Test
    void suggestionDefaultsOfResearchR15() {
        runner.run(context -> {
            AiPlannerProperties.Suggestions s = context.getBean(AiPlannerProperties.class).suggestions();
            assertThat(s.poolSize()).isEqualTo(30);
            assertThat(s.alternativesPerSlot()).isEqualTo(5);
            assertThat(s.tasteHistory()).isEqualTo(50);
            assertThat(s.weights().reuse()).isEqualTo(0.05);
            assertThat(s.ratingPriorMean()).isEqualTo(3.5);
            assertThat(s.ratingPriorWeight()).isEqualTo(5.0);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "pool-size=4", "pool-size=101", "alternatives-per-slot=2", "alternatives-per-slot=11",
            "taste-history=0", "taste-history=201", "weights.reuse=-0.1", "rating-prior-mean=0.5",
            "rating-prior-mean=5.5", "rating-prior-weight=-1"})
    void suggestionValuesOutOfRangeAreRejected(String setting) {
        runner.withPropertyValues("wikicook.ai-planner.suggestions." + setting)
                .run(context -> assertThat(context).hasFailed());
    }
}
