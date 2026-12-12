package com.wikicook.nutrition.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.wikicook.nutrition.NutritionSeed;
import com.wikicook.support.AbstractPostgresIT;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/** T009: one definition of "displayable" for every reader (research R12). */
@SpringBootTest
class NutritionVisibilitySqlIT extends AbstractPostgresIT {

    private static final String FP = "c".repeat(64);

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    NamedParameterJdbcTemplate named;

    private NutritionSeed seed;

    @BeforeEach
    void setUp() {
        seed = new NutritionSeed(jdbc);
    }

    private long published(String title) {
        return seed.recipe(title, "PUBLISHED", 2, seed.line(seed.ingredient("Gạo", "PLANT"), "100", seed.gram));
    }

    private void row(long recipe, String status, boolean hidden) {
        jdbc.update("""
                INSERT INTO recipe_nutrition (recipe_id, status, kcal, protein_g, carbs_g, fat_g, input_fingerprint,
                                              is_hidden, hidden_reason)
                VALUES (?, ?, CASE WHEN ? = 'AVAILABLE' THEN 500 END, CASE WHEN ? = 'AVAILABLE' THEN 20 END,
                        CASE WHEN ? = 'AVAILABLE' THEN 60 END, CASE WHEN ? = 'AVAILABLE' THEN 15 END, ?, ?,
                        CASE WHEN ? THEN 'Sai' END)
                """, recipe, status, status, status, status, status, FP, hidden, hidden);
    }

    @Test
    void onlyPublishedAvailableAndNotHidden() {
        long visible = published("Cơm tấm sườn");
        long calculating = published("Bún chả Hà Nội");
        long failed = published("Bánh xèo miền Tây");
        long hidden = published("Gỏi cuốn tôm thịt");
        long noRow = published("Chả giò rế");
        long archived = published("Cá kho tộ");
        row(visible, "AVAILABLE", false);
        row(calculating, "CALCULATING", false);
        row(failed, "FAILED", false);
        row(hidden, "AVAILABLE", true);
        row(archived, "AVAILABLE", false);
        jdbc.update("UPDATE recipes SET status = 'ARCHIVED', archived_at = now() WHERE id = ?", archived);
        List<Long> ids = List.of(visible, calculating, failed, hidden, noRow, archived);

        List<Long> shown = named.queryForList("""
                SELECT r.id FROM recipes r JOIN recipe_nutrition n ON n.recipe_id = r.id
                 WHERE r.id IN (:ids) AND %s
                """.formatted(NutritionVisibilitySql.visible("r", "n")), new MapSqlParameterSource("ids", ids),
                Long.class);

        assertThat(shown).containsExactly(visible);
    }

    @Test
    void aliasesMustBeIdentifiers() {
        assertThatThrownBy(() -> NutritionVisibilitySql.visible("r; DROP TABLE recipes", "n"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> NutritionVisibilitySql.visible("r", "")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void neverUsesDietLabels() { // FR-019
        assertThat(NutritionVisibilitySql.visible("r", "n")).doesNotContain("diet_labels");
    }
}
