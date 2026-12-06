package com.wikicook.recipe.repository;

import com.wikicook.recipe.dto.EditorOptionsDto.LookupOptionDto;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/** Read model of the recipe detail page (data-model 5): one recipe with its lookups, rows, steps and media. */
@Repository
public class RecipeDetailQueryRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public RecipeDetailQueryRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record Header(long id, Long authorId, String authorName, String status, String title, String description,
                         String coverUrl, LookupOptionDto cuisine, LookupOptionDto category, String difficulty,
                         Integer prep, Integer cook, Integer total, Integer servings, BigDecimal ratingAvg,
                         int reviewCount, String videoUrl, String videoPlatform, String sourceName, String sourceUrl,
                         Instant publishedAt) {
    }

    public record TagRow(long id, String kind, String slug, String name) {
    }

    public record IngredientRow(String groupName, long ingredientId, String name, BigDecimal quantity,
                                String unitCode, String unitName, String amountText, String note, boolean optional) {
    }

    public record StepRow(long id, int position, String title, String content, Integer timerSeconds) {
    }

    public Optional<Header> header(long recipeId) {
        List<Header> rows = jdbc.query("""
                SELECT r.id, r.author_id, u.display_name, r.status, r.title, r.description,
                       (SELECT coalesce(m.external_url, '/api/v1/media/' || m.storage_key)
                          FROM recipe_media m WHERE m.recipe_id = r.id AND m.role = 'COVER') AS cover_url,
                       c.id AS c_id, c.slug AS c_slug, c.name AS c_name,
                       k.id AS k_id, k.slug AS k_slug, k.name AS k_name,
                       r.difficulty, r.prep_time_minutes, r.cook_time_minutes, r.total_time_minutes, r.servings,
                       r.rating_avg, r.review_count, r.video_url, r.video_platform, r.source_name, r.source_url,
                       r.published_at
                FROM recipes r
                LEFT JOIN users u ON u.id = r.author_id
                LEFT JOIN cuisines c ON c.id = r.cuisine_id
                LEFT JOIN categories k ON k.id = r.category_id
                WHERE r.id = :id
                """, Map.of("id", recipeId), (rs, i) -> new Header(rs.getLong("id"), longOrNull(rs, "author_id"),
                rs.getString("display_name"), rs.getString("status"), rs.getString("title"),
                rs.getString("description"), rs.getString("cover_url"), option(rs, "c"), option(rs, "k"),
                rs.getString("difficulty"), intOrNull(rs, "prep_time_minutes"), intOrNull(rs, "cook_time_minutes"),
                intOrNull(rs, "total_time_minutes"), intOrNull(rs, "servings"), rs.getBigDecimal("rating_avg"),
                rs.getInt("review_count"), rs.getString("video_url"), rs.getString("video_platform"),
                rs.getString("source_name"), rs.getString("source_url"), instant(rs.getTimestamp("published_at"))));
        return rows.stream().findFirst();
    }

    public List<TagRow> tags(long recipeId) {
        return jdbc.query("""
                SELECT t.id, t.kind, t.slug, t.name FROM recipe_tags rt JOIN tags t ON t.id = rt.tag_id
                WHERE rt.recipe_id = :id ORDER BY t.position, t.name, t.id
                """, Map.of("id", recipeId),
                (rs, i) -> new TagRow(rs.getLong("id"), rs.getString("kind"), rs.getString("slug"), rs.getString("name")));
    }

    public List<IngredientRow> ingredients(long recipeId) {
        return jdbc.query("""
                SELECT ri.group_name, ri.ingredient_id, i.name, ri.quantity, un.code, un.name_vi, ri.amount_text,
                       ri.note, ri.is_optional
                FROM recipe_ingredients ri
                JOIN ingredients i ON i.id = ri.ingredient_id
                JOIN units un ON un.id = ri.unit_id
                WHERE ri.recipe_id = :id ORDER BY ri.position
                """, Map.of("id", recipeId), (rs, i) -> new IngredientRow(rs.getString("group_name"),
                rs.getLong("ingredient_id"), rs.getString("name"), rs.getBigDecimal("quantity"), rs.getString("code"),
                rs.getString("name_vi"), rs.getString("amount_text"), rs.getString("note"),
                rs.getBoolean("is_optional")));
    }

    public List<StepRow> steps(long recipeId) {
        return jdbc.query("""
                SELECT id, position, title, content, timer_seconds FROM recipe_steps
                WHERE recipe_id = :id ORDER BY position
                """, Map.of("id", recipeId), (rs, i) -> new StepRow(rs.getLong("id"), rs.getInt("position"),
                rs.getString("title"), rs.getString("content"), intOrNull(rs, "timer_seconds")));
    }

    /** Step photo URLs by step id, in display order. */
    public Map<Long, List<String>> stepImages(long recipeId) {
        Map<Long, List<String>> images = new HashMap<>();
        jdbc.query("""
                SELECT step_id, coalesce(external_url, '/api/v1/media/' || storage_key) AS url FROM recipe_media
                WHERE recipe_id = :id AND role = 'STEP' ORDER BY step_id, position
                """, Map.of("id", recipeId), rs -> {
                    images.computeIfAbsent(rs.getLong("step_id"), k -> new ArrayList<>()).add(rs.getString("url"));
                });
        return images;
    }

    private static LookupOptionDto option(ResultSet rs, String prefix) throws SQLException {
        long id = rs.getLong(prefix + "_id");
        return rs.wasNull() ? null : new LookupOptionDto(id, rs.getString(prefix + "_slug"), rs.getString(prefix + "_name"));
    }

    private static Long longOrNull(ResultSet rs, String column) throws SQLException {
        long value = rs.getLong(column);
        return rs.wasNull() ? null : value;
    }

    private static Integer intOrNull(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    private static Instant instant(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toInstant();
    }
}
