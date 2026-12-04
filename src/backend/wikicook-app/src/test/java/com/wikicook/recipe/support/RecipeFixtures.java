package com.wikicook.recipe.support;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Rows for 060 tests on the shared database: two users, lookups (every slug and code unique per instance),
 * ingredients, a PUBLISHED imported recipe with a source, and a builder for drafts.
 */
public final class RecipeFixtures {

    private final JdbcTemplate jdbc;
    private final String suffix = UUID.randomUUID().toString().substring(0, 8);

    public final long user1;
    public final long user2;
    public final long vietnam;
    public final long inactiveCuisine;
    public final long soup;
    public final long boil;
    public final long fry;
    public final long inactiveMethod;
    public final long quickTag;
    public final long riceCooker;
    /** {@code requires_quantity = true}. */
    public final long gram;
    /** "vừa đủ": {@code requires_quantity = false}. */
    public final long toTaste;
    public final long inactiveUnit;
    public final long onion;
    public final long fish;
    public final long salt;

    public RecipeFixtures(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        user1 = newUser("Duy");
        user2 = newUser("Khách");
        vietnam = insertId("INSERT INTO cuisines (name, slug) VALUES ('Việt Nam', ?) RETURNING id", slug("vn"));
        inactiveCuisine = insertId("INSERT INTO cuisines (name, slug, is_active) VALUES ('Cũ', ?, false) RETURNING id",
                slug("old"));
        soup = insertId("INSERT INTO categories (name, slug) VALUES ('Món canh', ?) RETURNING id", slug("canh"));
        boil = tag("METHOD", "Luộc", "luoc", true);
        fry = tag("METHOD", "Chiên", "chien", true);
        inactiveMethod = tag("METHOD", "Hun khói", "hun-khoi", false);
        quickTag = tag("TAG", "Món nhanh", "mon-nhanh", true);
        riceCooker = tag("EQUIPMENT", "Nồi cơm điện", "noi-com-dien", true);
        gram = unit("g", true, true);
        toTaste = unit("vd", false, true);
        inactiveUnit = unit("old", true, false);
        onion = ingredient("Hành lá");
        fish = ingredient("Cá lóc");
        salt = ingredient("Muối");
    }

    public String slug(String base) {
        return base + "-" + suffix;
    }

    public long newUser(String displayName) {
        return insertId("INSERT INTO users (email, display_name, email_verified_at) VALUES (?, ?, now()) RETURNING id",
                "u-" + UUID.randomUUID() + "@test.local", displayName);
    }

    public long tag(String kind, String name, String slugBase, boolean active) {
        return insertId("INSERT INTO tags (kind, name, slug, is_active) VALUES (?, ?, ?, ?) RETURNING id", kind, name,
                slug(slugBase), active);
    }

    public long unit(String codeBase, boolean requiresQuantity, boolean active) {
        return insertId("""
                INSERT INTO units (code, name_vi, unit_type, requires_quantity, is_active)
                VALUES (?, ?, 'MASS', ?, ?) RETURNING id
                """, codeBase + "-" + suffix, codeBase, requiresQuantity, active);
    }

    /** An APPROVED ingredient, reused when the normalized name already exists. */
    public long ingredient(String name) {
        List<Long> existing = jdbc.queryForList(
                "SELECT id FROM ingredients WHERE name_normalized = f_unaccent(lower(trim(?))) AND status = 'APPROVED'",
                Long.class, name);
        if (!existing.isEmpty()) {
            return existing.getFirst();
        }
        return insertId("""
                INSERT INTO ingredients (name, name_normalized, kind) VALUES (?, f_unaccent(lower(trim(?))), 'PLANT')
                RETURNING id
                """, name, name);
    }

    /** A PROPOSED ingredient of {@code userId}. */
    public long proposedIngredient(String name, long userId) {
        return insertId("""
                INSERT INTO ingredients (name, name_normalized, kind, status, proposed_by)
                VALUES (?, f_unaccent(lower(trim(?))), 'OTHER', 'PROPOSED', ?) RETURNING id
                """, name, name, userId);
    }

    public DraftBuilder draft(long authorId) {
        return new DraftBuilder(authorId);
    }

    /** A PUBLISHED recipe imported from angingon.com (author null, {@code source_name} set). */
    public long publishedImported(String title) {
        long id = insertId("""
                INSERT INTO recipes (title, cuisine_id, category_id, difficulty, servings, prep_time_minutes,
                                     cook_time_minutes, status, published_at, source_name, source_url, imported_at)
                VALUES (?, ?, ?, 'EASY', 3, 10, 15, 'PUBLISHED', now(), 'angingon.com', ?, now())
                RETURNING id
                """, title, vietnam, soup, "https://angingon.com/" + slug("mon"));
        jdbc.update("""
                INSERT INTO recipe_ingredients (recipe_id, ingredient_id, quantity, unit_id, amount_text, position)
                VALUES (?, ?, 500, ?, '500', 1)
                """, id, fish, gram);
        jdbc.update("INSERT INTO recipe_steps (recipe_id, position, content, timer_seconds) VALUES (?, 1, 'Kho', 900)",
                id);
        return id;
    }

    public int historyRows(long recipeId) {
        return jdbc.queryForObject("SELECT count(*) FROM recipe_status_history WHERE recipe_id = ?", Integer.class,
                recipeId);
    }

    private long insertId(String sql, Object... args) {
        return jdbc.queryForObject(sql, Long.class, args);
    }

    /** Defaults: an empty DRAFT. {@link #complete()} fills everything submit needs (cover included). */
    public final class DraftBuilder {

        private final long authorId;
        private String status = "DRAFT";
        private String title;
        private boolean complete;
        private OffsetDateTime updatedAt = OffsetDateTime.now();
        private final List<String> historyMessages = new ArrayList<>();

        private DraftBuilder(long authorId) {
            this.authorId = authorId;
        }

        public DraftBuilder title(String value) {
            title = value;
            return this;
        }

        public DraftBuilder status(String value) {
            status = value;
            return this;
        }

        public DraftBuilder complete() {
            complete = true;
            return this;
        }

        public DraftBuilder updatedAt(OffsetDateTime value) {
            updatedAt = value;
            return this;
        }

        /** A history row with this moderator message, in call order. */
        public DraftBuilder historyMessage(String message) {
            historyMessages.add(message);
            return this;
        }

        public long create() {
            boolean published = status.equals("PUBLISHED") || status.equals("ARCHIVED");
            boolean filled = complete || !status.equals("DRAFT");
            long id = insertId("""
                    INSERT INTO recipes (author_id, title, description, cuisine_id, category_id, difficulty, servings,
                                         prep_time_minutes, cook_time_minutes, status, published_at, updated_at)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    RETURNING id
                    """, authorId, title != null ? title : (filled ? "Canh chua cá lóc" : null),
                    filled ? "Canh chua miền Tây" : null, filled ? vietnam : null, filled ? soup : null,
                    filled ? "MEDIUM" : null, filled ? 4 : null, filled ? 15 : null, filled ? 25 : null, status,
                    published ? OffsetDateTime.now() : null, updatedAt);
            if (filled) {
                jdbc.update("""
                        INSERT INTO recipe_ingredients (recipe_id, ingredient_id, quantity, unit_id, amount_text, position)
                        VALUES (?, ?, 1, ?, '1', 1)
                        """, id, fish, gram);
                jdbc.update("INSERT INTO recipe_steps (recipe_id, position, content) VALUES (?, 1, 'Nấu canh')", id);
                jdbc.update("INSERT INTO recipe_tags (recipe_id, tag_id) VALUES (?, ?)", id, boil);
                jdbc.update("""
                        INSERT INTO recipe_media (recipe_id, role, storage_key, content_type, size_bytes)
                        VALUES (?, 'COVER', ?, 'image/jpeg', 1000)
                        """, id, UUID.randomUUID() + ".jpg");
            }
            for (int i = 0; i < historyMessages.size(); i++) {
                jdbc.update("""
                        INSERT INTO recipe_status_history (recipe_id, from_status, to_status, message, created_at)
                        VALUES (?, 'PENDING', 'REVISION_REQUESTED', ?, now() + make_interval(secs => ?))
                        """, id, historyMessages.get(i), i);
            }
            return id;
        }
    }
}
