package com.wikicook.nutrition.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Whether a recipe can be read publicly: only {@code PUBLISHED} ones (data-model.md section 4, research R14). */
@Repository
public class PublishedRecipeQuery {

    private final JdbcTemplate jdbc;

    public PublishedRecipeQuery(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** The servings of a published recipe; empty when it does not exist or is not published. */
    public Optional<Integer> servingsOfPublished(long recipeId) {
        List<Integer> servings = jdbc.queryForList(
                "SELECT servings FROM recipes WHERE id = ? AND status = 'PUBLISHED'", Integer.class, recipeId);
        return servings.stream().findFirst();
    }
}
