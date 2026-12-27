package com.wikicook.nutrition.repository;

import com.wikicook.nutrition.domain.IngredientKind;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/** Reads what an estimate is made from; never the title, the author or anything about a user (FR-004). */
@Repository
public class EstimationInputQuery {

    private final NamedParameterJdbcTemplate jdbc;

    public EstimationInputQuery(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** {@code recipes.servings}, wrapped so a missing recipe and a recipe without servings stay apart. */
    public record Servings(Integer value) {
    }

    /** One {@code recipe_ingredients} row with the catalogue fields the estimate needs. */
    public record IngredientRow(int position, long ingredientId, String name, IngredientKind kind,
                                BigDecimal quantity, long unitId, String unitName, boolean requiresQuantity,
                                boolean optional) {
    }

    public Optional<Servings> servings(long recipeId) {
        return jdbc.query("SELECT servings FROM recipes WHERE id = :id", new MapSqlParameterSource("id", recipeId),
                (rs, rowNum) -> new Servings(rs.getObject("servings", Integer.class))).stream().findFirst();
    }

    public List<IngredientRow> ingredients(long recipeId) {
        return jdbc.query("""
                SELECT ri.position, ri.ingredient_id, i.name, i.kind, ri.quantity, ri.unit_id, u.name_vi,
                       u.requires_quantity, ri.is_optional
                  FROM recipe_ingredients ri
                  JOIN ingredients i ON i.id = ri.ingredient_id
                  JOIN units u ON u.id = ri.unit_id
                 WHERE ri.recipe_id = :id
                 ORDER BY ri.position
                """, new MapSqlParameterSource("id", recipeId), (rs, rowNum) -> new IngredientRow(
                rs.getInt("position"), rs.getLong("ingredient_id"), rs.getString("name"),
                IngredientKind.valueOf(rs.getString("kind")), rs.getBigDecimal("quantity"), rs.getLong("unit_id"),
                rs.getString("name_vi"), rs.getBoolean("requires_quantity"), rs.getBoolean("is_optional")));
    }

    /** The text of the steps, only to tell whether the recipe fries something; it is never sent to the AI. */
    public String steps(long recipeId) {
        return String.join("\n", jdbc.queryForList(
                "SELECT coalesce(title, '') || ' ' || coalesce(content, '') FROM recipe_steps WHERE recipe_id = :id",
                new MapSqlParameterSource("id", recipeId), String.class));
    }

    /** Allergen codes of every ingredient of the recipe, optional and "to taste" ones included (research R8). */
    public Set<String> allergenCodes(long recipeId) {
        return new HashSet<>(jdbc.queryForList("""
                SELECT DISTINCT a.code
                  FROM recipe_ingredients ri
                  JOIN ingredient_allergens ia ON ia.ingredient_id = ri.ingredient_id
                  JOIN allergens a ON a.id = ia.allergen_id
                 WHERE ri.recipe_id = :id
                """, new MapSqlParameterSource("id", recipeId), String.class));
    }
}
