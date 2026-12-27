package com.wikicook.nutrition.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.nutrition.domain.DietLabel;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.domain.IngredientKind;
import com.wikicook.nutrition.service.ValidationResult.Accepted;
import com.wikicook.nutrition.service.ValidationResult.Rejected;
import java.util.Set;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** T023: every rule of research R8, plain Java, no Spring (SC-003). */
class NutritionValidatorTest {

    private static final CatalogueFacts NO_FACTS = new CatalogueFacts(Set.of(), Set.of(IngredientKind.PLANT));

    private final NutritionValidator validator = new NutritionValidator();

    /** Totals for the whole recipe, as the LLM is asked for them. */
    private static String json(Object kcal, Object protein, Object carbs, Object fat, String labels) {
        return """
                {"kcal": %s, "protein_g": %s, "carbs_g": %s, "fat_g": %s, "diet_labels": %s}
                """.formatted(kcal, protein, carbs, fat, labels);
    }

    /** 4 servings of 520 kcal, 30 P, 60 C, 15 F: E = 495, 5% off. */
    private static String valid(String labels) {
        return json(2080, 120, 240, 60, labels);
    }

    private ValidationResult validate(String raw, int servings) {
        return validator.validate(raw, servings, NO_FACTS);
    }

    private static FailureReason reason(ValidationResult result) {
        assertThat(result).isInstanceOf(Rejected.class);
        return ((Rejected) result).reason();
    }

    private static Accepted accepted(ValidationResult result) {
        assertThat(result).isInstanceOf(Accepted.class);
        return (Accepted) result;
    }

    @Test
    void lowSodiumIsDroppedWhenAnIngredientHasNoAmount() { // salt "to taste": the AI never saw how much
        CatalogueFacts unmeasured = new CatalogueFacts(Set.of(), Set.of(IngredientKind.OTHER), true);

        Accepted result = accepted(validator.validate(valid("[\"LOW_SODIUM\", \"DAIRY_FREE\"]"), 4, unmeasured));

        assertThat(result.labels()).containsExactly(DietLabel.DAIRY_FREE);
        assertThat(result.droppedLabels()).containsExactly("LOW_SODIUM");
    }

    @Nested
    class Structure { // US3-1

        @ParameterizedTest
        @ValueSource(strings = {
                "Xin lỗi, tôi không thể ước tính.",
                "",
                "[]",
                "{\"kcal\": 2080, \"protein_g\": 120, \"carbs_g\": 240, \"diet_labels\": []}",
                "{\"kcal\": \"2080\", \"protein_g\": 120, \"carbs_g\": 240, \"fat_g\": 60}",
                "{\"kcal\": NaN, \"protein_g\": 120, \"carbs_g\": 240, \"fat_g\": 60}",
                "{\"kcal\": Infinity, \"protein_g\": 120, \"carbs_g\": 240, \"fat_g\": 60}",
                "{\"kcal\": 1e400, \"protein_g\": 120, \"carbs_g\": 240, \"fat_g\": 60}",
                "{\"kcal\": null, \"protein_g\": 120, \"carbs_g\": 240, \"fat_g\": 60}"})
        void malformedRepliesAreRejected(String raw) {
            assertThat(reason(validate(raw, 4))).isEqualTo(FailureReason.MALFORMED);
        }

        @Test
        void nullReplyIsMalformed() {
            assertThat(reason(validate(null, 4))).isEqualTo(FailureReason.MALFORMED);
        }

        @Test
        void aMarkdownFenceAroundTheJsonIsTolerated() {
            assertThat(accepted(validate("```json\n" + valid("[]") + "```", 4)).kcal()).isEqualTo(520);
        }

        @Test
        void missingLabelsMeansNoLabels() {
            Accepted result = accepted(validate("{\"kcal\": 2080, \"protein_g\": 120, \"carbs_g\": 240, \"fat_g\": 60}",
                    4));
            assertThat(result.labels()).isEmpty();
        }
    }

    @Nested
    class Negative { // US3-2

        @Test
        void anyNegativeValueIsRejected() {
            assertThat(reason(validate(json(-1, 120, 240, 60, "[]"), 4))).isEqualTo(FailureReason.NEGATIVE);
            assertThat(reason(validate(json(2080, -5, 240, 60, "[]"), 4))).isEqualTo(FailureReason.NEGATIVE);
            assertThat(reason(validate(json(2080, 120, -0.5, 60, "[]"), 4))).isEqualTo(FailureReason.NEGATIVE);
            assertThat(reason(validate(json(2080, 120, 240, -60, "[]"), 4))).isEqualTo(FailureReason.NEGATIVE);
        }
    }

    @Nested
    class Range { // US3-2, edge case "50 servings"

        @Test
        void exactly3000KcalPerServingIsAccepted() {
            // 12,000 / 4 = 3,000 kcal; 4·150 + 4·300 + 9·133.33 ≈ 3,000
            assertThat(accepted(validate(json(12000, 600, 1200, 533.3, "[]"), 4)).kcal()).isEqualTo(3000);
        }

        @Test
        void justAbove3000KcalPerServingIsRejected() {
            assertThat(reason(validate(json(12004, 600, 1200, 533.3, "[]"), 4)))
                    .isEqualTo(FailureReason.OUT_OF_RANGE);
        }

        @Test
        void aMacroAbove300GramsPerServingIsRejected() {
            assertThat(reason(validate(json(2080, 1204, 240, 60, "[]"), 4))).isEqualTo(FailureReason.OUT_OF_RANGE);
        }

        @Test
        void fiftyServingsAreCheckedPerServing() {
            // 50 servings of 400 kcal: 20,000 kcal for the pot is fine
            Accepted result = accepted(validate(json(20000, 1000, 2500, 500, "[]"), 50));
            assertThat(result.kcal()).isEqualTo(400);
            assertThat(result.proteinG()).isEqualTo(20);
        }
    }

    @Nested
    class Macro { // US3-3

        @Test
        void exactly20PercentOffIsAccepted() {
            // per serving: P = 25 → E = 100; kcal 120 is 20% above
            assertThat(accepted(validate(json(120, 25, 0, 0, "[]"), 1)).kcal()).isEqualTo(120);
            assertThat(accepted(validate(json(80, 25, 0, 0, "[]"), 1)).kcal()).isEqualTo(80);
        }

        @Test
        void justAbove20PercentIsRejected() {
            assertThat(reason(validate(json(120.1, 25, 0, 0, "[]"), 1))).isEqualTo(FailureReason.MACRO_MISMATCH);
            assertThat(reason(validate(json(2080, 104, 208, 48, "[]"), 4))).isEqualTo(FailureReason.MACRO_MISMATCH);
        }

        @Test
        void tinyValuesAreNotCompared() {
            // tea: 10 kcal against E = 2, both below 20 kcal
            assertThat(accepted(validate(json(10, 0.5, 0, 0, "[]"), 1)).kcal()).isEqualTo(10);
            // but not when only one of them is small
            assertThat(reason(validate(json(10, 25, 0, 0, "[]"), 1))).isEqualTo(FailureReason.MACRO_MISMATCH);
        }
    }

    @Nested
    class Order {

        @Test
        void theFirstFailingRuleGivesTheReason() {
            // negative and out of range and mismatched: NEGATIVE comes first
            assertThat(reason(validate(json(99999, -1, 0, 0, "[]"), 1))).isEqualTo(FailureReason.NEGATIVE);
            // out of range and mismatched: OUT_OF_RANGE comes first
            assertThat(reason(validate(json(99999, 1, 0, 0, "[]"), 1))).isEqualTo(FailureReason.OUT_OF_RANGE);
        }
    }

    @Nested
    class Labels { // US3-4, FR-010

        @Test
        void unknownLabelsAreDroppedAndTheRestKept() {
            Accepted result = accepted(validate(valid("[\"Keto\", \"VEGAN\", \"Paleo\"]"), 4));
            assertThat(result.labels()).containsExactly(DietLabel.VEGAN);
            assertThat(result.droppedLabels()).containsExactly("Keto", "Paleo");
            assertThat(result.kcal()).isEqualTo(520);
        }

        @ParameterizedTest
        @CsvSource(delimiter = '|', value = {
                "Gluten-Free|GLUTEN_FREE", "gluten free|GLUTEN_FREE", "  dairy_free |DAIRY_FREE",
                "Nut-Free|NUT_FREE", "Low Sodium|LOW_SODIUM", "vegetarian|VEGETARIAN", "Vegan|VEGAN"})
        void labelsAreNormalised(String raw, DietLabel expected) {
            assertThat(accepted(validate(valid("[\"" + raw + "\"]"), 4)).labels()).containsExactly(expected);
        }

        @Test
        void htmlAndNonStringsAreDropped() { // NFR-005
            Accepted result = accepted(validate(valid("[\"<img src=x onerror=alert(1)>\", 42, null, \"VEGAN\"]"), 4));
            assertThat(result.labels()).containsExactly(DietLabel.VEGAN);
        }

        @Test
        void duplicatesCountOnce() {
            assertThat(accepted(validate(valid("[\"VEGAN\", \"vegan\"]"), 4)).labels()).containsExactly(DietLabel.VEGAN);
        }
    }

    @Nested
    class Contradiction { // US3-5, FR-011

        private Accepted withFacts(Set<String> allergens, Set<IngredientKind> kinds) {
            return accepted(validator.validate(
                    valid("[\"GLUTEN_FREE\", \"DAIRY_FREE\", \"NUT_FREE\", \"LOW_SODIUM\", \"VEGETARIAN\", \"VEGAN\"]"),
                    4, new CatalogueFacts(allergens, kinds)));
        }

        @Test
        void glutenFreeDroppedWithGluten() {
            assertThat(withFacts(Set.of("GLUTEN"), Set.of(IngredientKind.PLANT)).labels())
                    .doesNotContain(DietLabel.GLUTEN_FREE).contains(DietLabel.VEGAN);
        }

        @Test
        void dairyFreeDroppedWithMilkOrDairy() {
            assertThat(withFacts(Set.of("MILK"), Set.of(IngredientKind.PLANT)).labels())
                    .doesNotContain(DietLabel.DAIRY_FREE);
            assertThat(withFacts(Set.of(), Set.of(IngredientKind.DAIRY)).labels())
                    .doesNotContain(DietLabel.DAIRY_FREE, DietLabel.VEGAN).contains(DietLabel.VEGETARIAN);
        }

        @Test
        void nutFreeDroppedWithPeanutOrTreeNut() {
            assertThat(withFacts(Set.of("PEANUT"), Set.of(IngredientKind.PLANT)).labels())
                    .doesNotContain(DietLabel.NUT_FREE);
            assertThat(withFacts(Set.of("TREE_NUT"), Set.of(IngredientKind.PLANT)).labels())
                    .doesNotContain(DietLabel.NUT_FREE);
        }

        @Test
        void vegetarianAndVeganDroppedWithMeatOrSeafood() {
            for (IngredientKind kind : Set.of(IngredientKind.MEAT, IngredientKind.SEAFOOD)) {
                assertThat(withFacts(Set.of(), Set.of(kind)).labels())
                        .doesNotContain(DietLabel.VEGETARIAN, DietLabel.VEGAN);
            }
        }

        @Test
        void veganDroppedWithEggDairyOrHoney() {
            for (IngredientKind kind : Set.of(IngredientKind.EGG, IngredientKind.DAIRY, IngredientKind.HONEY)) {
                assertThat(withFacts(Set.of(), Set.of(kind)).labels())
                        .doesNotContain(DietLabel.VEGAN).contains(DietLabel.VEGETARIAN);
            }
        }

        @Test
        void lowSodiumIsNeverDroppedByTheCatalogue() {
            assertThat(withFacts(Set.of("GLUTEN", "MILK", "PEANUT"), Set.of(IngredientKind.values())).labels())
                    .containsExactly(DietLabel.LOW_SODIUM);
        }

        @Test
        void droppedLabelsAreReported() {
            Accepted result = withFacts(Set.of("PEANUT"), Set.of(IngredientKind.PLANT));
            assertThat(result.droppedLabels()).containsExactly("NUT_FREE");
        }
    }

    @Nested
    class Rounding { // FR-015

        @Test
        void checksUseUnroundedValuesAndResultsAreRounded() {
            // 3 servings: 1,561 / 3 = 520.33 kcal, 91 / 3 = 30.33 P, 179 / 3 = 59.67 C, 46 / 3 = 15.33 F
            Accepted result = accepted(validate(json(1561, 91, 179, 46, "[]"), 3));
            assertThat(result.kcal()).isEqualTo(520);
            assertThat(result.proteinG()).isEqualTo(30);
            assertThat(result.carbsG()).isEqualTo(60);
            assertThat(result.fatG()).isEqualTo(15);
        }

        @Test
        void a3000Point4KcalServingIsRejectedBeforeRounding() {
            assertThat(reason(validate(json(3000.4, 150, 300, 133.4, "[]"), 1))).isEqualTo(FailureReason.OUT_OF_RANGE);
        }
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
        "MILK, true, false", "EGG, true, false", "FISH, true, true", "CRUSTACEAN, true, true", "MOLLUSC, true, true",
        "SOY, false, false", "PEANUT, false, false"})
    void anAnimalAllergenContradictsTheMeatFreeLabels(String allergen, boolean vegan, boolean vegetarian) {
        // imported ingredients have kind OTHER, so the allergen links are often all the catalogue knows (FR-011)
        CatalogueFacts facts = new CatalogueFacts(java.util.Set.of(allergen), java.util.Set.of(IngredientKind.OTHER));

        assertThat(NutritionValidator.contradicts(DietLabel.VEGAN, facts)).isEqualTo(vegan);
        assertThat(NutritionValidator.contradicts(DietLabel.VEGETARIAN, facts)).isEqualTo(vegetarian);
    }
}
