package com.wikicook.aiplanner.repository;

import com.pgvector.PGvector;
import com.wikicook.aiplanner.config.AiPlannerProperties;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/**
 * {@link TasteProfileQuery} over {@code collection_recipes} (080) and {@code reviews} (070), research R15. Not a bean
 * yet: those tables have no migration, so {@link EmptyTasteProfileQuery} runs instead. Register it (and write T085a)
 * once both specs have their tables.
 */
public class JdbcTasteProfileQuery implements TasteProfileQuery {

    private final NamedParameterJdbcTemplate jdbc;
    private final int history;
    private final String model;

    public JdbcTasteProfileQuery(NamedParameterJdbcTemplate jdbc, AiPlannerProperties properties, String model) {
        this.jdbc = jdbc;
        this.history = properties.suggestions().tasteHistory();
        this.model = model;
    }

    @Override
    public Optional<float[]> tasteVector(long userId) {
        List<String> vectors = jdbc.queryForList("""
                SELECT e.embedding::text
                  FROM (SELECT recipe_id, max(at) AS at
                          FROM (SELECT cr.recipe_id, cr.created_at AS at
                                  FROM collection_recipes cr JOIN collections c ON c.id = cr.collection_id
                                 WHERE c.user_id = :userId
                                UNION ALL
                                SELECT rv.recipe_id, rv.created_at
                                  FROM reviews rv
                                 WHERE rv.user_id = :userId AND rv.rating >= 4 AND rv.status = 'VISIBLE') liked
                         GROUP BY recipe_id
                         ORDER BY max(at) DESC
                         LIMIT :history) recent
                  JOIN recipe_embeddings e ON e.recipe_id = recent.recipe_id AND e.model = :model
                """, new MapSqlParameterSource("userId", userId).addValue("history", history).addValue("model", model),
                String.class);
        if (vectors.isEmpty()) {
            return Optional.empty();
        }
        float[] mean = null;
        for (String text : vectors) {
            float[] v = parse(text);
            if (mean == null) {
                mean = new float[v.length];
            }
            for (int i = 0; i < v.length; i++) {
                mean[i] += v[i];
            }
        }
        double norm = 0;
        for (float x : mean) {
            norm += x * x;
        }
        if (norm == 0) {
            return Optional.empty();
        }
        float scale = (float) (1 / Math.sqrt(norm));
        for (int i = 0; i < mean.length; i++) {
            mean[i] *= scale;
        }
        return Optional.of(mean);
    }

    private static float[] parse(String text) {
        try {
            return new PGvector(text).toArray();
        } catch (SQLException e) {
            throw new IllegalStateException("Unreadable vector in recipe_embeddings", e);
        }
    }
}
