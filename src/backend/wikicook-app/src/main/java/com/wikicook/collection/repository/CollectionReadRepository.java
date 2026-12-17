package com.wikicook.collection.repository;

import com.wikicook.collection.dto.CollectionRecipeItem;
import java.sql.Timestamp;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Read model of the card data. The recipe module on main has only an entity, so this reads {@code recipes} and the
 * COVER row of {@code recipe_media} with the same expression the search and the planner use (research R7).
 */
@Repository
public class CollectionReadRepository {

    public record RecipeInfo(long id, String title, String status) {

        public boolean published() {
            return "PUBLISHED".equals(status);
        }
    }

    public record Counts(int total, int unavailable) {
    }

    /** A list of the user that holds a recipe. */
    public record Held(long collectionId, boolean isDefault) {
    }

    private static final String COVER = """
            (SELECT COALESCE(m.external_url, '/api/v1/media/' || m.storage_key) FROM recipe_media m
              WHERE m.recipe_id = r.id AND m.role = 'COVER')""";

    private final NamedParameterJdbcTemplate jdbc;

    public CollectionReadRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<RecipeInfo> recipeInfo(long recipeId) {
        return jdbc.query("SELECT id, title, status FROM recipes WHERE id = :id", new MapSqlParameterSource("id", recipeId),
                (rs, n) -> new RecipeInfo(rs.getLong("id"), rs.getString("title"), rs.getString("status")))
                .stream().findFirst();
    }

    /** Item count and unavailable count of each list, in one statement. */
    public Map<Long, Counts> counts(Collection<Long> collectionIds) {
        Map<Long, Counts> out = new HashMap<>();
        if (collectionIds.isEmpty()) {
            return out;
        }
        jdbc.query("""
                SELECT cr.collection_id, count(*) AS total, count(*) FILTER (WHERE r.status <> 'PUBLISHED') AS unavailable
                  FROM collection_recipes cr JOIN recipes r ON r.id = cr.recipe_id
                 WHERE cr.collection_id IN (:ids) GROUP BY cr.collection_id
                """, new MapSqlParameterSource("ids", collectionIds),
                rs -> {
                    out.put(rs.getLong("collection_id"), new Counts(rs.getInt("total"), rs.getInt("unavailable")));
                });
        return out;
    }

    /** Up to {@code perList} photos of AVAILABLE recipes per list, newest first, in one statement (US5-8). */
    public Map<Long, List<String>> previews(Collection<Long> collectionIds, int perList) {
        Map<Long, List<String>> out = new HashMap<>();
        if (collectionIds.isEmpty()) {
            return out;
        }
        jdbc.query("""
                SELECT collection_id, cover FROM (
                    SELECT cr.collection_id, %s AS cover,
                           row_number() OVER (PARTITION BY cr.collection_id ORDER BY cr.added_at DESC, cr.recipe_id DESC) AS rn
                      FROM collection_recipes cr JOIN recipes r ON r.id = cr.recipe_id
                     WHERE cr.collection_id IN (:ids) AND r.status = 'PUBLISHED'
                       AND EXISTS (SELECT 1 FROM recipe_media m WHERE m.recipe_id = r.id AND m.role = 'COVER')) t
                 WHERE rn <= :n ORDER BY collection_id, rn
                """.formatted(COVER), new MapSqlParameterSource("ids", collectionIds).addValue("n", perList),
                rs -> {
                    out.computeIfAbsent(rs.getLong("collection_id"), k -> new java.util.ArrayList<>())
                            .add(rs.getString("cover"));
                });
        return out;
    }

    /** Which of the lists hold the recipe (dialog, FR-012). */
    public Set<Long> collectionsHolding(long recipeId, Collection<Long> collectionIds) {
        if (collectionIds.isEmpty()) {
            return Set.of();
        }
        return new HashSet<>(jdbc.queryForList("""
                SELECT collection_id FROM collection_recipes WHERE recipe_id = :r AND collection_id IN (:ids)
                """, new MapSqlParameterSource("r", recipeId).addValue("ids", collectionIds), Long.class));
    }

    /** For cards: for each recipe the user's lists that hold it, the default one included (key: recipe id). */
    public Map<Long, List<Held>> listsHolding(long userId, Collection<Long> recipeIds) {
        Map<Long, List<Held>> out = new LinkedHashMap<>();
        if (recipeIds.isEmpty()) {
            return out;
        }
        jdbc.query("""
                SELECT cr.recipe_id, c.id, c.is_default
                  FROM collection_recipes cr JOIN collections c ON c.id = cr.collection_id
                 WHERE c.user_id = :u AND cr.recipe_id IN (:ids) ORDER BY cr.recipe_id, c.id
                """, new MapSqlParameterSource("u", userId).addValue("ids", recipeIds), rs -> {
            out.computeIfAbsent(rs.getLong("recipe_id"), k -> new java.util.ArrayList<>())
                    .add(new Held(rs.getLong("id"), rs.getBoolean("is_default")));
        });
        return out;
    }

    public long countItems(long collectionId) {
        Long n = jdbc.queryForObject("SELECT count(*) FROM collection_recipes WHERE collection_id = :c",
                new MapSqlParameterSource("c", collectionId), Long.class);
        return n == null ? 0 : n;
    }

    /** One page of items in the order of FR-018; an unavailable item shows only the name saved with it (FR-020). */
    public List<CollectionRecipeItem> page(long collectionId, boolean byName, int limit, int offset) {
        String order = byName
                ? "lower(CASE WHEN r.status = 'PUBLISHED' THEN r.title ELSE cr.recipe_name END), cr.recipe_id"
                : "cr.added_at DESC, cr.recipe_id DESC";
        return jdbc.query("""
                SELECT cr.recipe_id, cr.recipe_name, cr.added_at, r.status, r.title, r.total_time_minutes, r.difficulty,
                       r.rating_avg, r.review_count, %s AS cover
                  FROM collection_recipes cr JOIN recipes r ON r.id = cr.recipe_id
                 WHERE cr.collection_id = :c ORDER BY %s LIMIT :limit OFFSET :offset
                """.formatted(COVER, order), new MapSqlParameterSource("c", collectionId).addValue("limit", limit)
                .addValue("offset", offset), (rs, n) -> {
            boolean available = "PUBLISHED".equals(rs.getString("status"));
            Timestamp addedAt = rs.getTimestamp("added_at");
            if (!available) {
                return new CollectionRecipeItem(rs.getLong("recipe_id"), false, rs.getString("recipe_name"),
                        addedAt.toInstant(), null, null, null, null, null);
            }
            return new CollectionRecipeItem(rs.getLong("recipe_id"), true, rs.getString("title"), addedAt.toInstant(),
                    rs.getString("cover"), rs.getObject("total_time_minutes", Integer.class), rs.getString("difficulty"),
                    rs.getInt("review_count") > 0 ? rs.getBigDecimal("rating_avg") : null, rs.getInt("review_count"));
        });
    }
}
