package com.wikicook.nutrition.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.nutrition.NutritionSeed;
import com.wikicook.nutrition.domain.IngredientKind;
import com.wikicook.support.AbstractPostgresIT;
import java.lang.reflect.RecordComponent;
import java.math.BigDecimal;
import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/** T008: what goes to the LLM and what is left out (FR-004, FR-012, FR-013, research R5, R8). */
@SpringBootTest
class EstimationInputBuilderIT extends AbstractPostgresIT {

    @Autowired
    EstimationInputBuilder builder;

    @Autowired
    JdbcTemplate jdbc;

    private NutritionSeed seed;

    @BeforeEach
    void setUp() {
        seed = new NutritionSeed(jdbc);
    }

    @Test
    void toTasteAndOptionalIngredientsAreLeftOut() { // FR-012, FR-013
        long b = seed.recipeB();

        EstimationInput input = builder.build(b).orElseThrow();

        assertThat(input.servings()).isEqualTo(2);
        assertThat(input.included()).singleElement().satisfies(included -> {
            assertThat(included.name()).startsWith("Bí đỏ");
            assertThat(included.quantity()).isEqualByComparingTo(new BigDecimal("300"));
            assertThat(included.unit()).isEqualTo("gam");
        });
        assertThat(input.toTaste()).singleElement().asString().startsWith("Muối");
        assertThat(input.optional()).singleElement().asString().startsWith("Ngò");
    }

    @Test
    void aMissingQuantityIsToTasteEvenWithAMeasuredUnit() { // FR-012
        long tea = seed.recipe("Trà đá", "PUBLISHED", 1,
                seed.line(seed.ingredient("Trà", "PLANT"), "5", seed.gram),
                seed.line(seed.ingredient("Đường", "OTHER"), null, seed.gram));

        EstimationInput input = builder.build(tea).orElseThrow();

        assertThat(input.included()).extracting(EstimationInput.IncludedIngredient::name)
                .singleElement().asString().startsWith("Trà");
        assertThat(input.toTaste()).singleElement().asString().startsWith("Đường");
    }

    @Test
    void catalogueFactsCoverEveryIngredientEvenOptional() { // research R8
        long c = seed.recipeC();

        CatalogueFacts facts = builder.build(c).orElseThrow().facts();

        assertThat(facts.allergenCodes()).containsExactlyInAnyOrder("MILK", "PEANUT");
        assertThat(facts.kinds()).containsExactlyInAnyOrder(IngredientKind.PLANT, IngredientKind.DAIRY);
    }

    @Test
    void toTasteIngredientsCountForTheFactsToo() {
        long salt = seed.ingredient("Bơ lạt", "DAIRY", "MILK");
        long r = seed.recipe("Bánh mì nướng", "PUBLISHED", 2,
                seed.line(seed.ingredient("Bánh mì", "PLANT", "GLUTEN"), "200", seed.gram),
                seed.line(salt, null, seed.toTaste));

        CatalogueFacts facts = builder.build(r).orElseThrow().facts();

        assertThat(facts.allergenCodes()).containsExactlyInAnyOrder("GLUTEN", "MILK");
        assertThat(facts.kinds()).contains(IngredientKind.DAIRY);
    }

    @Test
    void nullServingsStayNull() {
        assertThat(builder.build(seed.recipeE()).orElseThrow().servings()).isNull();
    }

    @Test
    void onlyToTasteMeansNothingIncluded() {
        EstimationInput input = builder.build(seed.recipeD()).orElseThrow();
        assertThat(input.included()).isEmpty();
        assertThat(input.toTaste()).hasSize(2);
    }

    @Test
    void unknownRecipeIsEmpty() {
        assertThat(builder.build(Long.MAX_VALUE)).isEmpty();
    }

    @Test
    void fingerprintIgnoresIngredientNames() { // FR-008
        long a = seed.recipeA();
        String before = builder.build(a).orElseThrow().fingerprint();
        jdbc.update("""
                UPDATE ingredients SET name = name || ' tươi', name_normalized = f_unaccent(lower(trim(name || ' tươi')))
                 WHERE id IN (SELECT ingredient_id FROM recipe_ingredients WHERE recipe_id = ?)
                """, a);

        EstimationInput after = builder.build(a).orElseThrow();

        assertThat(after.fingerprint()).hasSize(64).isEqualTo(before);
        assertThat(after.included()).allSatisfy(i -> assertThat(i.name()).endsWith(" tươi"));
    }

    @Test
    void fingerprintFollowsQuantities() { // FR-005
        long a = seed.recipeA();
        String before = builder.build(a).orElseThrow().fingerprint();
        jdbc.update("UPDATE recipe_ingredients SET quantity = 350 WHERE recipe_id = ? AND position = 2", a);

        assertThat(builder.build(a).orElseThrow().fingerprint()).isNotEqualTo(before);
    }

    @Test
    void noTitleAuthorOrUserInTheInput() { // FR-004
        long author = seed.user("CONTRIBUTOR");
        long a = seed.recipeA();
        jdbc.update("UPDATE recipes SET author_id = ? WHERE id = ?", author, a);

        EstimationInput input = builder.build(a).orElseThrow();

        assertThat(Arrays.stream(EstimationInput.class.getRecordComponents()).map(RecordComponent::getName))
                .containsExactlyInAnyOrder("servings", "included", "toTaste", "optional", "facts", "fingerprint");
        assertThat(input.toString()).doesNotContain("Phở bò").doesNotContain("@wikicook.test")
                .doesNotContain("Người dùng thử");
    }
}
