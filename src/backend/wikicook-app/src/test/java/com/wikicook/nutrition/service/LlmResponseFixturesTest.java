package com.wikicook.nutrition.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.nutrition.domain.DietLabel;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.domain.IngredientKind;
import com.wikicook.nutrition.service.ValidationResult.Accepted;
import com.wikicook.nutrition.service.ValidationResult.Rejected;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * T024: every reply in src/test/resources/nutrition/llm-responses/ gets the expected verdict (SC-003, NFR-005). Each
 * bad reply must be rejected; replies with bad labels keep their numbers and lose only the labels.
 */
class LlmResponseFixturesTest {

    /** Recipe A: noodles (gluten), beef. */
    private static final CatalogueFacts RECIPE_A = new CatalogueFacts(Set.of("GLUTEN"),
            Set.of(IngredientKind.PLANT, IngredientKind.MEAT));
    /** Recipe C: milk, peanut. */
    private static final CatalogueFacts RECIPE_C = new CatalogueFacts(Set.of("MILK", "PEANUT"),
            Set.of(IngredientKind.PLANT, IngredientKind.DAIRY));

    private final NutritionValidator validator = new NutritionValidator();

    private static String read(String file) throws IOException {
        try (InputStream in = LlmResponseFixturesTest.class.getResourceAsStream("/nutrition/llm-responses/" + file)) {
            assertThat(in).as(file).isNotNull();
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "malformed.txt, MALFORMED",
            "missing-fat.json, MALFORMED",
            "negative.json, NEGATIVE",
            "over-3000.json, OUT_OF_RANGE",
            "macro-off-25pct.json, MACRO_MISMATCH"})
    void badRepliesAreRejected(String file, FailureReason expected) throws IOException {
        ValidationResult result = validator.validate(read(file), 4, RECIPE_A);

        assertThat(result).isInstanceOf(Rejected.class);
        assertThat(((Rejected) result).reason()).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "valid.json|4|A|DAIRY_FREE,NUT_FREE",
            "unknown-label.json|4|A|",
            "html-label.json|4|A|",
            "dairy-free-with-milk.json|2|C|"})
    void goodRepliesKeepTheirNumbersAndOnlySafeLabels(String file, int servings, String recipe, String labels)
            throws IOException {
        ValidationResult result = validator.validate(read(file), servings, "C".equals(recipe) ? RECIPE_C : RECIPE_A);

        assertThat(result).isInstanceOf(Accepted.class);
        Accepted accepted = (Accepted) result;
        assertThat(accepted.kcal()).isEqualTo(520);
        assertThat(accepted.proteinG()).isEqualTo(30);
        assertThat(accepted.carbsG()).isEqualTo(60);
        assertThat(accepted.fatG()).isEqualTo(15);
        List<DietLabel> expected = labels == null ? List.of()
                : List.of(labels.split(",")).stream().map(DietLabel::valueOf).toList();
        assertThat(accepted.labels()).containsExactlyElementsOf(expected);
        assertThat(accepted.labels()).allSatisfy(label -> assertThat(label.name()).matches("[A-Z_]+"));
    }
}
