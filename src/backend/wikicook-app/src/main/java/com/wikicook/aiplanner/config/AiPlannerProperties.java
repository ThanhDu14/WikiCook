package com.wikicook.aiplanner.config;

import com.wikicook.mealplan.domain.Meal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.ConstructorBinding;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;

/** {@code wikicook.ai-planner.*}. */
@Validated
@ConfigurationProperties("wikicook.ai-planner")
public record AiPlannerProperties(
        @Valid @NotNull @DefaultValue MealCutoffs mealCutoffs,
        @Valid @NotNull @DefaultValue Suggestions suggestions) {

    @ConstructorBinding
    public AiPlannerProperties {
    }

    /** With the default suggestion settings. */
    public AiPlannerProperties(MealCutoffs mealCutoffs) {
        this(mealCutoffs, Suggestions.DEFAULTS);
    }

    /**
     * {@code wikicook.ai-planner.suggestions.*}: swapping a draft dish and "Gợi ý cho bạn" (research R15).
     *
     * @param poolSize            recipes read from the DB before reranking a slot's suggestions
     * @param alternativesPerSlot ranked alternatives sent with each meal of a draft
     * @param tasteHistory        most recent saved or highly rated recipes making the taste vector
     * @param ratingPriorMean     {@code m} of the smoothed rating
     * @param ratingPriorWeight   {@code C} of the smoothed rating, in reviews
     */
    public record Suggestions(
            @Min(5) @Max(100) @DefaultValue("30") int poolSize,
            @Min(3) @Max(10) @DefaultValue("5") int alternativesPerSlot,
            @Min(1) @Max(200) @DefaultValue("50") int tasteHistory,
            @Valid @NotNull @DefaultValue Weights weights,
            @DecimalMin("1") @DecimalMax("5") @DefaultValue("3.5") double ratingPriorMean,
            @DecimalMin("0") @DefaultValue("5") double ratingPriorWeight) {

        public static final Suggestions DEFAULTS = new Suggestions(30, 5, 50, new Weights(0.05), 3.5, 5);

        /** @param reuse weight of shared main ingredients; small so it only breaks near ties */
        public record Weights(@DecimalMin("0") @DefaultValue("0.05") double reuse) {
        }
    }

    /** Vietnam time after which today's meal can no longer be planned (research R12, edge case "Chủ nhật tối"). */
    public record MealCutoffs(
            @NotNull @DateTimeFormat(pattern = "HH:mm") @DefaultValue("10:00") LocalTime breakfast,
            @NotNull @DateTimeFormat(pattern = "HH:mm") @DefaultValue("14:00") LocalTime lunch,
            @NotNull @DateTimeFormat(pattern = "HH:mm") @DefaultValue("20:00") LocalTime dinner) {

        public LocalTime of(Meal meal) {
            return switch (meal) {
                case BREAKFAST -> breakfast;
                case LUNCH -> lunch;
                case DINNER -> dinner;
            };
        }
    }
}
