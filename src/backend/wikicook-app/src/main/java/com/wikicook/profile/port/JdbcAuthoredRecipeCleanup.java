package com.wikicook.profile.port;

import org.springframework.jdbc.core.JdbcTemplate;

/**
 * The stand-in for the recipe module (spec 060 is not on {@code main}): plain SQL on {@code recipes} and
 * {@code recipe_revisions}. It does not remove picture files, because nothing stores recipe pictures yet; 060 will, and
 * brings its own {@link AuthoredRecipeCleanupPort}.
 */
public class JdbcAuthoredRecipeCleanup implements AuthoredRecipeCleanupPort {

    private final JdbcTemplate jdbc;

    public JdbcAuthoredRecipeCleanup(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void deleteUnpublished(long userId) {
        // open revisions of the recipes that stay; those of the recipes deleted below go with them (ON DELETE CASCADE)
        jdbc.update("""
                DELETE FROM recipe_revisions
                WHERE status IN ('DRAFT', 'PENDING', 'REVISION_REQUESTED')
                  AND recipe_id IN (SELECT id FROM recipes WHERE author_id = ? AND status IN ('PUBLISHED', 'ARCHIVED'))
                """, userId);
        jdbc.update("""
                DELETE FROM recipes
                WHERE author_id = ? AND status IN ('DRAFT', 'PENDING', 'REVISION_REQUESTED', 'REJECTED')
                """, userId);
    }
}
