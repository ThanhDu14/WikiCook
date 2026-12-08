package com.wikicook.aiplanner.repository;

import com.pgvector.PGvector;
import com.wikicook.aiplanner.config.AiPlannerProperties;
import com.wikicook.aiplanner.domain.RankedRecipe;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * What {@code SlotReranker} reads from the database (research R15): category, first five ingredients, cuisine,
 * rating and the vector of the model in use. Read only, never calls a provider.
 */
@Repository
public class RerankFeatureQuery {

    private static final String SELECT = """
            SELECT r.id, r.title, r.cuisine_id, cu.name AS cuisine_name, r.category_id, r.total_time_minutes,
                   r.rating_avg, r.review_count, e.embedding::text AS embedding,
                   ARRAY(SELECT ri.ingredient_id FROM recipe_ingredients ri
                          WHERE ri.recipe_id = r.id ORDER BY ri.position LIMIT 5) AS ingredient_ids,
                   ARRAY(SELECT i.name FROM recipe_ingredients ri JOIN ingredients i ON i.id = ri.ingredient_id
                          WHERE ri.recipe_id = r.id ORDER BY ri.position LIMIT 5) AS ingredient_names
              FROM recipes r
              LEFT JOIN cuisines cu ON cu.id = r.cuisine_id
              LEFT JOIN recipe_embeddings e ON e.recipe_id = r.id AND e.model = :model
            """;
    /** Bayesian average of the rating (research R15): few reviews pull towards the prior mean. */
    private static final String SMOOTHED = "(r.review_count * r.rating_avg + :priorWeight * :priorMean)"
            + " / NULLIF(r.review_count + :priorWeight, 0)";

    private final NamedParameterJdbcTemplate jdbc;
    private final AiPlannerProperties.Suggestions settings;

    public RerankFeatureQuery(NamedParameterJdbcTemplate jdbc, AiPlannerProperties properties) {
        this.jdbc = jdbc;
        this.settings = properties.suggestions();
    }

    /** The recipes of {@code ids} that exist, by id; a vector of another model counts as none. */
    public Map<Long, RankedRecipe> features(Collection<Long> ids, String model) {
        Map<Long, RankedRecipe> byId = new LinkedHashMap<>();
        if (ids.isEmpty()) {
            return byId;
        }
        jdbc.query(SELECT + " WHERE r.id IN (:ids) ORDER BY r.id",
                new MapSqlParameterSource("ids", ids).addValue("model", model),
                (ResultSet rs) -> {
                    RankedRecipe recipe = recipe(rs);
                    byId.put(recipe.recipeId(), recipe);
                });
        return byId;
    }

    /**
     * The wide pool of a slot's suggestions among {@code eligibleIds}: preferred cuisine first, then the {@code k}
     * nearest to {@code taste} when there is one, else the best smoothed rating of each category in turn; with a
     * taste vector, recipes not
     * embedded yet get a share of the pool so new ones are still suggested (FR-029).
     */
    public List<RankedRecipe> pool(Collection<Long> eligibleIds, Set<Long> preferredCuisineIds, float[] taste,
                                   String model, int k) {
        if (eligibleIds.isEmpty()) {
            return List.of();
        }
        MapSqlParameterSource params = new MapSqlParameterSource("ids", eligibleIds)
                .addValue("model", model)
                .addValue("k", k)
                // IN () is not valid SQL; -1 matches no cuisine
                .addValue("preferred", preferredCuisineIds.isEmpty() ? Set.of(-1L) : preferredCuisineIds)
                .addValue("priorWeight", settings.ratingPriorWeight())
                .addValue("priorMean", settings.ratingPriorMean());
        if (taste == null) {
            // the best of each category in turn: by rating alone one kind (all the porridges) fills the pool
            return jdbc.query(SELECT + " WHERE r.id IN (:ids)"
                    + " ORDER BY (r.cuisine_id IN (:preferred)) DESC,"
                    + " ROW_NUMBER() OVER (PARTITION BY (r.cuisine_id IN (:preferred)), r.category_id"
                    + " ORDER BY " + SMOOTHED + " DESC NULLS LAST, r.id),"
                    + " " + SMOOTHED + " DESC NULLS LAST, r.id LIMIT :k",
                    params, (rs, rowNum) -> recipe(rs));
        }
        params.addValue("taste", new PGvector(taste)).addValue("tail", Math.max(1, k / 3));
        List<RankedRecipe> pool = new ArrayList<>(jdbc.query(SELECT + " WHERE r.id IN (:ids) AND e.recipe_id IS NOT NULL"
                + " ORDER BY (r.cuisine_id IN (:preferred)) DESC, e.embedding <=> :taste, r.id LIMIT :k",
                params, (rs, rowNum) -> recipe(rs)));
        pool.addAll(jdbc.query(SELECT + " WHERE r.id IN (:ids) AND e.recipe_id IS NULL"
                + " ORDER BY (r.cuisine_id IN (:preferred)) DESC, " + SMOOTHED + " DESC NULLS LAST, r.id LIMIT :tail",
                params, (rs, rowNum) -> recipe(rs)));
        return pool;
    }

    private static RankedRecipe recipe(ResultSet rs) throws SQLException {
        String vector = rs.getString("embedding");
        return new RankedRecipe(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getObject("cuisine_id", Long.class),
                rs.getString("cuisine_name"),
                rs.getObject("category_id", Long.class),
                Arrays.asList((Long[]) rs.getArray("ingredient_ids").getArray()),
                Arrays.asList((String[]) rs.getArray("ingredient_names").getArray()),
                rs.getObject("total_time_minutes", Integer.class),
                rs.getDouble("rating_avg"),
                rs.getInt("review_count"),
                vector == null ? null : new PGvector(vector).toArray());
    }
}
