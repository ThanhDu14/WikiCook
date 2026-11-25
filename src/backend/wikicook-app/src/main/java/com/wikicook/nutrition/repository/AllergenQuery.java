package com.wikicook.nutrition.repository;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * The allergens of a recipe from {@code ingredient_allergens} of every ingredient, optional ones included, each once
 * (US4-1, research R14). Read live on every request, so a catalogue change shows at once without the AI (US4-5).
 */
@Repository
public class AllergenQuery {

    /** One allergen of the catalogue. */
    public record Allergen(long id, String code, String name) {
    }

    private final JdbcTemplate jdbc;

    public AllergenQuery(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Allergen> forRecipe(long recipeId) {
        return jdbc.query("""
                SELECT a.id, a.code, a.name_vi
                  FROM allergens a
                 WHERE EXISTS (SELECT 1
                                 FROM recipe_ingredients ri
                                 JOIN ingredient_allergens ia ON ia.ingredient_id = ri.ingredient_id
                                WHERE ri.recipe_id = ? AND ia.allergen_id = a.id)
                 ORDER BY a.id
                """, (rs, n) -> new Allergen(rs.getLong("id"), rs.getString("code"), rs.getString("name_vi")),
                recipeId);
    }
}
