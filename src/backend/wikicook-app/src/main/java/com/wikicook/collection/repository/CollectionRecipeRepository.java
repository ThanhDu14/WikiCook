package com.wikicook.collection.repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/** {@code collection_recipes}: the only writer of the table (research R4). */
@Repository
public class CollectionRecipeRepository {

    /** One list of the user that holds a recipe. */
    public record Membership(long collectionId, boolean isDefault, Instant addedAt) {
    }

    private final NamedParameterJdbcTemplate jdbc;

    public CollectionRecipeRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** @return false when the recipe was already in the list (FR-010) */
    public boolean insertIfAbsent(long collectionId, long recipeId, String recipeName, Instant addedAt) {
        return jdbc.update("""
                INSERT INTO collection_recipes (collection_id, recipe_id, recipe_name, added_at)
                VALUES (:c, :r, :n, :at) ON CONFLICT DO NOTHING
                """, new MapSqlParameterSource("c", collectionId).addValue("r", recipeId).addValue("n", recipeName)
                .addValue("at", Timestamp.from(addedAt))) > 0;
    }

    public boolean delete(long collectionId, long recipeId) {
        return jdbc.update("DELETE FROM collection_recipes WHERE collection_id = :c AND recipe_id = :r",
                new MapSqlParameterSource("c", collectionId).addValue("r", recipeId)) > 0;
    }

    public boolean contains(long collectionId, long recipeId) {
        Boolean b = jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM collection_recipes WHERE collection_id = :c AND recipe_id = :r)",
                new MapSqlParameterSource("c", collectionId).addValue("r", recipeId), Boolean.class);
        return Boolean.TRUE.equals(b);
    }

    public int count(long collectionId) {
        Integer n = jdbc.queryForObject("SELECT count(*) FROM collection_recipes WHERE collection_id = :c",
                new MapSqlParameterSource("c", collectionId), Integer.class);
        return n == null ? 0 : n;
    }

    /** Every list of the user that holds the recipe, the default one included. */
    public List<Membership> membershipsOf(long userId, long recipeId) {
        return jdbc.query("""
                SELECT cr.collection_id, c.is_default, cr.added_at
                  FROM collection_recipes cr JOIN collections c ON c.id = cr.collection_id
                 WHERE c.user_id = :u AND cr.recipe_id = :r
                 ORDER BY c.is_default DESC, cr.collection_id
                """, new MapSqlParameterSource("u", userId).addValue("r", recipeId),
                (rs, n) -> new Membership(rs.getLong("collection_id"), rs.getBoolean("is_default"),
                        rs.getTimestamp("added_at").toInstant()));
    }

    /** Removes the recipe from every list of the user; @return the lists it left */
    public Set<Long> deleteFromAllLists(long userId, Collection<Long> recipeIds) {
        if (recipeIds.isEmpty()) {
            return Set.of();
        }
        return new HashSet<>(jdbc.queryForList("""
                DELETE FROM collection_recipes cr USING collections c
                 WHERE c.id = cr.collection_id AND c.user_id = :u AND cr.recipe_id IN (:ids)
                RETURNING cr.collection_id
                """, new MapSqlParameterSource("u", userId).addValue("ids", recipeIds), Long.class));
    }

    /** The items of one list whose recipe is not PUBLISHED (research R6). */
    public List<Long> unavailableIn(long collectionId) {
        return jdbc.queryForList("""
                SELECT cr.recipe_id FROM collection_recipes cr JOIN recipes r ON r.id = cr.recipe_id
                 WHERE cr.collection_id = :c AND r.status <> 'PUBLISHED'
                """, new MapSqlParameterSource("c", collectionId), Long.class);
    }

    /** Every recipe the user saved (the default list), for 030's picker. */
    public Set<Long> savedRecipeIds(long userId) {
        return new HashSet<>(jdbc.queryForList("""
                SELECT cr.recipe_id FROM collection_recipes cr JOIN collections c ON c.id = cr.collection_id
                 WHERE c.user_id = :u AND c.is_default
                """, new MapSqlParameterSource("u", userId), Long.class));
    }
}
