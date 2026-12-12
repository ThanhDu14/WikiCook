package com.wikicook.nutrition.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.ai.llm.LlmRequest;
import com.wikicook.nutrition.config.NutritionProperties;
import com.wikicook.nutrition.domain.DietLabel;
import com.wikicook.nutrition.domain.IngredientKind;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** T025: what the LLM sees (FR-004, FR-012, FR-013, NFR-004, research R7). */
class NutritionPromptBuilderTest {

    private static final EstimationInput RECIPE_B = new EstimationInput(2,
            List.of(new EstimationInput.IncludedIngredient("Bí đỏ", new BigDecimal("300.000"), "gam"),
                    new EstimationInput.IncludedIngredient("Tôm | khô\nloại 1", new BigDecimal("1.5"), "muỗng canh")),
            List.of("Muối"), List.of("Ngò"),
            new CatalogueFacts(Set.of("CRUSTACEAN"), Set.of(IngredientKind.PLANT, IngredientKind.SEAFOOD)),
            "f".repeat(64));

    private final NutritionPromptBuilder builder =
            new NutritionPromptBuilder(new NutritionProperties(5000, Duration.ofSeconds(4), "v1", true));

    @Test
    void listsServingsAndEveryIncludedIngredient() {
        String prompt = builder.build(RECIPE_B).userPrompt();

        assertThat(prompt).contains("Số khẩu phần: 2");
        assertThat(prompt).contains("Bí đỏ | 300 | gam");
        // a pipe or a line break in a name cannot add a column or a line
        assertThat(prompt).contains("Tôm / khô loại 1 | 1.5 | muỗng canh");
    }

    @Test
    void leavesOutToTasteAndOptionalIngredients() { // FR-012, FR-013
        LlmRequest request = builder.build(RECIPE_B);

        assertThat(request.userPrompt()).doesNotContain("Muối").doesNotContain("Ngò");
        assertThat(request.systemPrompt()).doesNotContain("Muối").doesNotContain("Ngò");
    }

    @Test
    void carriesNothingPersonal() { // FR-004, NFR-004: the input has no title, author, email or id to leak
        LlmRequest request = builder.build(RECIPE_B);

        assertThat(request.userPrompt() + request.systemPrompt())
                .doesNotContain("@")
                .doesNotContain("f".repeat(64))
                .doesNotContain("CRUSTACEAN");
    }

    @Test
    void asksForTheTotalOfTheWholeRecipe() { // research R7
        String system = builder.build(RECIPE_B).systemPrompt();

        assertThat(system).containsIgnoringCase("tổng").containsIgnoringCase("cả công thức");
        assertThat(system).contains("kcal", "protein_g", "carbs_g", "fat_g", "diet_labels");
        for (DietLabel label : DietLabel.values()) {
            assertThat(system).contains(label.name());
        }
    }

    @Test
    void sendsAFixedJsonSchemaAndTemperatureZero() throws Exception {
        LlmRequest request = builder.build(RECIPE_B);

        assertThat(request.temperature()).isZero();
        JsonNode schema = new ObjectMapper().readTree(request.responseSchema());
        assertThat(schema.at("/properties").fieldNames()).toIterable()
                .containsExactlyInAnyOrder("kcal", "protein_g", "carbs_g", "fat_g", "diet_labels");
        assertThat(schema.at("/required")).hasSize(5);
        assertThat(schema.at("/properties/diet_labels/items/enum")).extracting(JsonNode::asText)
                .containsExactly("GLUTEN_FREE", "DAIRY_FREE", "NUT_FREE", "LOW_SODIUM", "VEGETARIAN", "VEGAN");
    }

    @Test
    void anUnknownPromptVersionFailsAtStartUp() {
        assertThatThrownBy(() -> new NutritionPromptBuilder(new NutritionProperties(5000, Duration.ZERO, "v999", true)))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("nutrition.v999");
    }
}
