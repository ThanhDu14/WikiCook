package com.wikicook.nutrition;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Test data of quickstart section 1 (T020): recipes A–E, the real allergen codes seeded by V211 ({@code GLUTEN},
 * {@code MILK}, {@code PEANUT}, {@code TREE_NUT}), a "to taste" unit and the admin / moderator / allergy accounts.
 * Every call creates new rows (unique suffixes), so tests never depend on each other's data.
 */
public final class NutritionSeed {

    private final JdbcTemplate jdbc;
    private final String suffix = UUID.randomUUID().toString().substring(0, 8);
    private final AtomicInteger ingredients = new AtomicInteger();
    private final long cuisineId;
    private final long categoryId;
    public final long gram;
    public final long ml;
    /** {@code units.requires_quantity = false}: "vừa ăn" (FR-012). */
    public final long toTaste;

    public NutritionSeed(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        cuisineId = jdbc.queryForObject("INSERT INTO cuisines (name, slug) VALUES ('Việt Nam', ?) RETURNING id",
                Long.class, "nu-c-" + suffix);
        categoryId = jdbc.queryForObject("INSERT INTO categories (name, slug) VALUES ('Món chính', ?) RETURNING id",
                Long.class, "nu-k-" + suffix);
        gram = unit("g", "gam", "MASS", true);
        ml = unit("ml", "ml", "VOLUME", true);
        toTaste = unit("to_taste", "vừa ăn", "NONE", false);
    }

    private long unit(String code, String name, String type, boolean requiresQuantity) {
        return jdbc.queryForObject("""
                INSERT INTO units (code, name_vi, unit_type, requires_quantity) VALUES (?, ?, ?, ?) RETURNING id
                """, Long.class, code + "-" + suffix, name, type, requiresQuantity);
    }

    /** Id of a seeded allergen (V211); never invents a code. */
    public long allergen(String code) {
        return jdbc.queryForObject("SELECT id FROM allergens WHERE code = ?", Long.class, code);
    }

    /** A new approved ingredient; the suffix keeps names unique, so kinds and allergens never leak between calls. */
    public long ingredient(String name, String kind, String... allergenCodes) {
        String unique = name + " " + suffix + "-" + ingredients.incrementAndGet();
        long id = jdbc.queryForObject("""
                INSERT INTO ingredients (name, name_normalized, kind) VALUES (?, f_unaccent(lower(trim(?))), ?)
                RETURNING id
                """, Long.class, unique, unique, kind);
        for (String code : allergenCodes) {
            jdbc.update("INSERT INTO ingredient_allergens (ingredient_id, allergen_id) VALUES (?, ?)", id,
                    allergen(code));
        }
        return id;
    }

    public String nameOf(long ingredientId) {
        return jdbc.queryForObject("SELECT name FROM ingredients WHERE id = ?", String.class, ingredientId);
    }

    public Line line(long ingredientId, String quantity, long unitId) {
        return new Line(ingredientId, quantity == null ? null : new BigDecimal(quantity), unitId, false);
    }

    public Line optional(long ingredientId, String quantity, long unitId) {
        return new Line(ingredientId, quantity == null ? null : new BigDecimal(quantity), unitId, true);
    }

    /** One line of {@code recipe_ingredients}; position is its index + 1. */
    public record Line(long ingredientId, BigDecimal quantity, long unitId, boolean optional) {
    }

    /** A recipe; {@code servings} may be null only for a DRAFT (schema CHECK {@code chk_recipes_complete}). */
    public long recipe(String title, String status, Integer servings, Line... lines) {
        long id = jdbc.queryForObject("""
                INSERT INTO recipes (title, cuisine_id, category_id, difficulty, servings, prep_time_minutes,
                                     cook_time_minutes, status, published_at)
                VALUES (?, ?, ?, 'EASY', ?, 10, 30, ?, CASE WHEN ? IN ('PUBLISHED', 'ARCHIVED') THEN now() END)
                RETURNING id
                """, Long.class, title, cuisineId, categoryId, servings, status, status);
        List<Line> all = new ArrayList<>(List.of(lines));
        for (int i = 0; i < all.size(); i++) {
            Line line = all.get(i);
            jdbc.update("""
                    INSERT INTO recipe_ingredients (recipe_id, ingredient_id, quantity, unit_id, is_optional, position)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """, id, line.ingredientId(), line.quantity(), line.unitId(), line.optional(), i + 1);
        }
        return id;
    }

    /** A: "Phở bò", every quantity given, 4 servings. */
    public long recipeA() {
        return recipe("Phở bò", "PUBLISHED", 4,
                line(ingredient("Bánh phở", "PLANT", "GLUTEN"), "400", gram),
                line(ingredient("Thịt bò", "MEAT"), "300", gram),
                line(ingredient("Hành lá", "PLANT"), "20", gram));
    }

    /** B: "Muối – vừa ăn" and "Ngò (tùy chọn)" next to counted ingredients. */
    public long recipeB() {
        return recipe("Canh bí đỏ", "PUBLISHED", 2,
                line(ingredient("Bí đỏ", "PLANT"), "300", gram),
                line(ingredient("Muối", "OTHER"), null, toTaste),
                optional(ingredient("Ngò", "PLANT"), "10", gram));
    }

    /** C: peanut (optional) and milk; AI may still suggest "Vegan" or "Dairy-free". */
    public long recipeC() {
        return recipe("Chè đậu phộng sữa", "PUBLISHED", 2,
                line(ingredient("Đậu xanh", "PLANT"), "200", gram),
                line(ingredient("Sữa tươi", "DAIRY", "MILK"), "200", ml),
                optional(ingredient("Đậu phộng rang", "PLANT", "PEANUT"), "30", gram));
    }

    /** D: only "to taste" ingredients: nothing to estimate. */
    public long recipeD() {
        return recipe("Nước chấm", "PUBLISHED", 2,
                line(ingredient("Muối", "OTHER"), null, toTaste),
                line(ingredient("Tiêu", "PLANT"), "1", toTaste));
    }

    /** E: servings NULL; the schema only allows that for a DRAFT. */
    public long recipeE() {
        return recipe("Gỏi cuốn", "DRAFT", null, line(ingredient("Bánh tráng", "PLANT"), "100", gram));
    }

    public long user(String role) {
        return jdbc.queryForObject("""
                INSERT INTO users (email, display_name, role) VALUES (?, 'Người dùng thử', ?) RETURNING id
                """, Long.class, role.toLowerCase() + "-" + UUID.randomUUID() + "@wikicook.test", role);
    }

    public long admin() {
        return user("ADMINISTRATOR");
    }

    public long moderator() {
        return user("MODERATOR");
    }

    /** {@code allergy@}: a member whose dietary profile lists peanut. */
    public long allergyUser() {
        long id = user("MEMBER");
        jdbc.update("INSERT INTO user_allergens (user_id, allergen_id) VALUES (?, ?)", id, allergen("PEANUT"));
        return id;
    }
}
