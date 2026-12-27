package com.wikicook.aiplanner.repository;

import com.pgvector.PGvector;
import com.wikicook.aiplanner.config.AiPlannerProperties;
import com.wikicook.aiplanner.domain.RankedRecipe;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumMap;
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

    /** Half a star of the smoothed rating per band; 0 has the dishes nobody rated, better ones are below it. */
    private static final String BY_RATING = """
            SELECT r.id, r.category_id AS kind, r.cuisine_id IN (:preferred) AS preferred,
                   floor(2 * :priorMean) - floor(2 * COALESCE(%s, :priorMean)) + :behind AS band
              FROM recipes r
             WHERE r.id IN (:ids)""".formatted(SMOOTHED);
    /** Band 0 is the {@code :nearest} dishes closest to the taste, if within 0.05 of the closest one. */
    private static final String BY_TASTE = """
            SELECT id, 0 AS kind, preferred,
                   GREATEST((row_number() OVER (PARTITION BY preferred ORDER BY distance, id) - 1) / :nearest,
                            floor((distance - min(distance) OVER (PARTITION BY preferred)) / 0.05)) AS band
              FROM (SELECT r.id, r.cuisine_id IN (:preferred) AS preferred, e.embedding <=> :taste AS distance
                      FROM recipes r JOIN recipe_embeddings e ON e.recipe_id = r.id AND e.model = :model
                     WHERE r.id IN (:ids)) near""";
    /**
     * {@code %s} gives each recipe a band; a hash of its id, not its position, gives it one of seven days, so planning
     * a dish does not move the others to another day.
     */
    private static final String POOLS = """
            WITH banded AS (%s),
            hashed AS (SELECT banded.*, hashtextextended(id::text, :seed) & 9223372036854775807 AS hash FROM banded),
            turns AS (SELECT hashed.*, day, (band * 7 + (hash %% 7 + 7 - day) %% 7)::int AS turn
                        FROM hashed CROSS JOIN unnest(ARRAY[:days]::int[]) AS day),
            in_kind AS (SELECT turns.*, row_number() OVER (PARTITION BY day, preferred, kind
                                                           ORDER BY turn, hash) AS nth FROM turns),
            placed AS (SELECT in_kind.*, row_number() OVER (PARTITION BY day
                              ORDER BY preferred DESC, nth, turn, hash) AS place FROM in_kind)
            SELECT r.id, r.title, r.cuisine_id, cu.name AS cuisine_name, r.category_id, r.total_time_minutes,
                   r.rating_avg, r.review_count, CASE WHEN :withVector THEN e.embedding::text END AS embedding,
                   placed.day, placed.turn, placed.place,
                   ARRAY(SELECT ri.ingredient_id FROM recipe_ingredients ri
                          WHERE ri.recipe_id = r.id ORDER BY ri.position LIMIT 5) AS ingredient_ids,
                   ARRAY(SELECT i.name FROM recipe_ingredients ri JOIN ingredients i ON i.id = ri.ingredient_id
                          WHERE ri.recipe_id = r.id ORDER BY ri.position LIMIT 5) AS ingredient_names
              FROM placed
              JOIN recipes r ON r.id = placed.id
              LEFT JOIN cuisines cu ON cu.id = r.cuisine_id
              LEFT JOIN recipe_embeddings e ON e.recipe_id = r.id AND e.model = :model
             WHERE placed.place <= :k
             ORDER BY placed.day, placed.place
            """;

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
     * The wide pool of each day's suggestions for a meal, among {@code eligibleIds}: preferred cuisine first, then the
     * {@code k} nearest to {@code taste} when there is one, else the best smoothed rating of each category in turn;
     * with a taste vector, recipes not embedded yet get a share of the pool so new ones are still suggested (FR-029).
     * Dishes about as good (within half a star, or about as near among the nearest) are dealt out to the days of the
     * week by {@code seed}, so two days show the same dish only when there are too few (FR-034a).
     *
     * @param seed the same one gives the same pools
     * @return the pool of each of {@code days}, best first
     */
    public Map<DayOfWeek, List<RankedRecipe>> pools(Collection<Long> eligibleIds, Set<Long> preferredCuisineIds,
                                                    float[] taste, String model, int k, long seed,
                                                    Set<DayOfWeek> days) {
        Map<DayOfWeek, List<RankedRecipe>> pools = new EnumMap<>(DayOfWeek.class);
        days.forEach(day -> pools.put(day, new ArrayList<>()));
        if (eligibleIds.isEmpty() || days.isEmpty()) {
            return pools;
        }
        MapSqlParameterSource params = new MapSqlParameterSource("ids", eligibleIds)
                .addValue("model", model)
                .addValue("k", k)
                .addValue("seed", seed)
                .addValue("days", days.stream().map(day -> day.getValue() - 1).toList())
                .addValue("withVector", taste != null)
                // with a taste, dishes it cannot judge (no vector yet) come one band after the nearest ones
                .addValue("behind", taste == null ? 0 : 1)
                // IN () is not valid SQL; -1 matches no cuisine
                .addValue("preferred", preferredCuisineIds.isEmpty() ? Set.of(-1L) : preferredCuisineIds)
                .addValue("priorWeight", settings.ratingPriorWeight())
                .addValue("priorMean", settings.ratingPriorMean());
        if (taste == null) {
            read(BY_RATING, params, pools);
            return pools;
        }
        params.addValue("taste", new PGvector(taste)).addValue("nearest", DayOfWeek.values().length * k / 2);
        read(BY_TASTE, params, pools);
        read(BY_RATING + " AND NOT EXISTS (SELECT 1 FROM recipe_embeddings e WHERE e.recipe_id = r.id"
                + " AND e.model = :model)", params.addValue("k", Math.max(1, k / 3)), pools);
        return pools;
    }

    private void read(String bands, MapSqlParameterSource params, Map<DayOfWeek, List<RankedRecipe>> pools) {
        jdbc.query(POOLS.formatted(bands), params, (ResultSet rs) -> {
            pools.get(DayOfWeek.of(rs.getInt("day") + 1)).add(recipe(rs, rs.getInt("turn"), rs.getInt("place")));
        });
    }

    private static RankedRecipe recipe(ResultSet rs) throws SQLException {
        return recipe(rs, 0, 0);
    }

    private static RankedRecipe recipe(ResultSet rs, int turn, int place) throws SQLException {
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
                vector == null ? null : new PGvector(vector).toArray(),
                turn,
                place);
    }
}
