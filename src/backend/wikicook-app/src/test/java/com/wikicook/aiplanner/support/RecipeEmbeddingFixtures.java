package com.wikicook.aiplanner.support;

import com.wikicook.aiplanner.repository.RecipeEmbeddingRepository;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/** Hand-written vectors in {@code recipe_embeddings}, so ranking by taste is known in advance (research R17). */
public final class RecipeEmbeddingFixtures {

    private final RecipeEmbeddingRepository repository;

    public RecipeEmbeddingFixtures(NamedParameterJdbcTemplate jdbc) {
        this.repository = new RecipeEmbeddingRepository(jdbc);
    }

    /** {@code values} padded with zeros to {@code dimensions}. */
    public void vector(long recipeId, String model, int dimensions, float... values) {
        float[] vector = new float[dimensions];
        System.arraycopy(values, 0, vector, 0, values.length);
        repository.upsert(recipeId, vector, model, "fixture-" + recipeId);
    }
}
