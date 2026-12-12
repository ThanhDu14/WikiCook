package com.wikicook.nutrition.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.wikicook.nutrition.NutritionSeed;
import com.wikicook.support.AbstractPostgresIT;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

/** T006: the V303 constraints and cascades of data-model.md section 1. */
@SpringBootTest
class NutritionSchemaIT extends AbstractPostgresIT {

    private static final String FP = "a".repeat(64);

    @Autowired
    JdbcTemplate jdbc;

    private NutritionSeed seed;
    private long recipe;

    @BeforeEach
    void setUp() {
        seed = new NutritionSeed(jdbc);
        recipe = seed.recipeA();
    }

    private void insert(String status, Integer kcal, Integer protein, Integer carbs, Integer fat, String labels) {
        jdbc.update("""
                INSERT INTO recipe_nutrition (recipe_id, status, kcal, protein_g, carbs_g, fat_g, diet_labels,
                                              input_fingerprint)
                VALUES (?, ?, ?, ?, ?, ?, ?::varchar[], ?)
                """, recipe, status, kcal, protein, carbs, fat, labels, FP);
    }

    private void available(Integer kcal, Integer protein, Integer carbs, Integer fat) {
        insert("AVAILABLE", kcal, protein, carbs, fat, "{}");
    }

    @Test
    void statusIsOneOfThree() {
        assertThatThrownBy(() -> insert("HIDDEN", null, null, null, null, "{}"))
                .isInstanceOf(DataIntegrityViolationException.class);
        insert("CALCULATING", null, null, null, null, "{}");
        assertThat(row().get("status")).isEqualTo("CALCULATING");
    }

    @Test
    void kcalIsBetweenZeroAnd3000() {
        assertThatThrownBy(() -> available(3001, 10, 10, 10)).isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> available(-1, 10, 10, 10)).isInstanceOf(DataIntegrityViolationException.class);
        available(3000, 0, 0, 0);
    }

    @Test
    void macrosAreBetweenZeroAnd300() {
        assertThatThrownBy(() -> available(500, 301, 10, 10)).isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> available(500, 10, 301, 10)).isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> available(500, 10, 10, -1)).isInstanceOf(DataIntegrityViolationException.class);
        available(500, 300, 300, 300);
    }

    @Test
    void dietLabelsAreTheSixKnownOnes() {
        assertThatThrownBy(() -> insert("CALCULATING", null, null, null, null, "{VEGAN,KETO}"))
                .isInstanceOf(DataIntegrityViolationException.class);
        insert("CALCULATING", null, null, null, null,
                "{GLUTEN_FREE,DAIRY_FREE,NUT_FREE,LOW_SODIUM,VEGETARIAN,VEGAN}");
    }

    @Test
    void availableNeedsAllFourNumbers() {
        assertThatThrownBy(() -> available(500, 20, 60, null)).isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> available(null, 20, 60, 15)).isInstanceOf(DataIntegrityViolationException.class);
        insert("FAILED", null, null, null, null, "{}");
    }

    @Test
    void hiddenNeedsAReasonOfAtMost300Characters() {
        insert("CALCULATING", null, null, null, null, "{}");
        assertThatThrownBy(() -> jdbc.update("UPDATE recipe_nutrition SET is_hidden = true WHERE recipe_id = ?",
                recipe)).isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update(
                "UPDATE recipe_nutrition SET is_hidden = true, hidden_reason = ? WHERE recipe_id = ?",
                "x".repeat(301), recipe)).isInstanceOf(DataIntegrityViolationException.class);
        jdbc.update("UPDATE recipe_nutrition SET is_hidden = true, hidden_reason = ? WHERE recipe_id = ?",
                "x".repeat(300), recipe);
    }

    @Test
    void oneRowPerRecipe() {
        insert("CALCULATING", null, null, null, null, "{}");
        assertThatThrownBy(() -> insert("FAILED", null, null, null, null, "{}"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void deletingTheRecipeDeletesTheRow() {
        insert("CALCULATING", null, null, null, null, "{}");
        jdbc.update("DELETE FROM recipes WHERE id = ?", recipe);
        assertThat(count()).isZero();
    }

    @Test
    void deletingTheHidingAdminKeepsTheRow() {
        long admin = seed.admin();
        insert("CALCULATING", null, null, null, null, "{}");
        jdbc.update("""
                UPDATE recipe_nutrition SET is_hidden = true, hidden_reason = 'Sai', hidden_by = ? WHERE recipe_id = ?
                """, admin, recipe);
        jdbc.update("DELETE FROM users WHERE id = ?", admin);
        Map<String, Object> row = row();
        assertThat(row.get("hidden_by")).isNull();
        assertThat(row.get("is_hidden")).isEqualTo(true);
    }

    @Test
    void defaults() {
        jdbc.update("INSERT INTO recipe_nutrition (recipe_id, status, input_fingerprint) VALUES (?, 'CALCULATING', ?)",
                recipe, FP);
        Map<String, Object> row = jdbc.queryForMap("""
                SELECT cardinality(diet_labels) AS labels, low_confidence, is_hidden, created_at, updated_at
                  FROM recipe_nutrition WHERE recipe_id = ?
                """, recipe);
        assertThat(row.get("labels")).isEqualTo(0);
        assertThat(row.get("low_confidence")).isEqualTo(false);
        assertThat(row.get("is_hidden")).isEqualTo(false);
        assertThat(row.get("created_at")).isNotNull();
        assertThat(row.get("updated_at")).isNotNull();
    }

    private Map<String, Object> row() {
        return jdbc.queryForMap("SELECT * FROM recipe_nutrition WHERE recipe_id = ?", recipe);
    }

    private int count() {
        return jdbc.queryForObject("SELECT count(*) FROM recipe_nutrition WHERE recipe_id = ?", Integer.class, recipe);
    }
}
