package com.wikicook.collection.support;

import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;

/** Users, recipes and lookups for the 080 tests; nothing is deleted, every row is unique to the instance. */
public final class CollectionFixtures {

    private final JdbcTemplate jdbc;
    private final String suffix = UUID.randomUUID().toString().substring(0, 8);
    private final long cuisine;
    private final long category;

    public CollectionFixtures(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        cuisine = jdbc.queryForObject("INSERT INTO cuisines (name, slug) VALUES ('Việt Nam', ?) RETURNING id", Long.class,
                "c-" + suffix);
        category = jdbc.queryForObject("INSERT INTO categories (name, slug) VALUES ('Món chính', ?) RETURNING id",
                Long.class, "m-" + suffix);
    }

    public long user() {
        return jdbc.queryForObject("INSERT INTO users (email, display_name) VALUES (?, 'Người dùng 080') RETURNING id",
                Long.class, "u-" + UUID.randomUUID() + "@example.com");
    }

    public long recipe(String title, String status) {
        return jdbc.queryForObject("""
                INSERT INTO recipes (title, cuisine_id, category_id, difficulty, servings, cook_time_minutes, status,
                                     published_at, archived_at)
                VALUES (?, ?, ?, 'EASY', 2, 20, ?, now(), CASE WHEN ? = 'ARCHIVED' THEN now() END) RETURNING id
                """, Long.class, title, cuisine, category, status, status);
    }

    public long published(String title) {
        return recipe(title, "PUBLISHED");
    }

    /** {@code count} published recipes in one statement; returns their ids. */
    public java.util.List<Long> publishedRecipes(int count) {
        return jdbc.queryForList("""
                INSERT INTO recipes (title, cuisine_id, category_id, difficulty, servings, cook_time_minutes, status, published_at)
                SELECT 'Món số ' || g, ?, ?, 'EASY', 2, 20, 'PUBLISHED', now() FROM generate_series(1, ?) g RETURNING id
                """, Long.class, cuisine, category, count);
    }

    public void setStatus(long recipeId, String status) {
        jdbc.update("UPDATE recipes SET status = ?, archived_at = CASE WHEN ? = 'ARCHIVED' THEN now() END WHERE id = ?",
                status, status, recipeId);
    }

    public void cover(long recipeId, String url) {
        jdbc.update("INSERT INTO recipe_media (recipe_id, role, external_url) VALUES (?, 'COVER', ?)", recipeId, url);
    }
}
