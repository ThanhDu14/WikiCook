package com.wikicook.recipe.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.wikicook.support.AbstractPostgresIT;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

/** V205 ({@code client_draft_id}, research R3) and {@code R__seed_recipe_taxonomy} (data-model 1). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class RecipeSchemaMigrationIT extends AbstractPostgresIT {

    private static final String SEED = "db/migration/R__seed_recipe_taxonomy.sql";

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    DataSource dataSource;

    private long user(String name) {
        return jdbc.queryForObject("INSERT INTO users (email, display_name) VALUES (?, ?) RETURNING id", Long.class,
                name + "-" + UUID.randomUUID() + "@test.local", name);
    }

    private long draft(long authorId, UUID clientDraftId) {
        return jdbc.queryForObject("INSERT INTO recipes (author_id, client_draft_id) VALUES (?, ?) RETURNING id",
                Long.class, authorId, clientDraftId);
    }

    @Test
    void clientDraftIdIsUniquePerAuthor() {
        long alice = user("alice");
        long bob = user("bob");
        UUID id = UUID.randomUUID();
        draft(alice, id);

        assertThatThrownBy(() -> draft(alice, id)).isInstanceOf(DuplicateKeyException.class);
        draft(bob, id);
        draft(alice, null);
        draft(alice, null);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM recipes WHERE author_id = ?", Integer.class, alice))
                .isEqualTo(3);
    }

    @Test
    void clientDraftIdColumnIsUuid() {
        assertThat(jdbc.queryForObject("""
                SELECT data_type FROM information_schema.columns
                WHERE table_name = 'recipes' AND column_name = 'client_draft_id'
                """, String.class)).isEqualTo("uuid");
    }

    @Test
    void seedCreatesMethodsEquipmentTagsAndCuisines() {
        assertThat(slugs("SELECT slug FROM tags WHERE kind = 'METHOD'"))
                .contains("chien", "xao", "luoc", "hap", "nuong", "kho", "chien-khong-dau", "om", "tron");
        assertThat(slugs("SELECT slug FROM tags WHERE kind = 'EQUIPMENT'"))
                .contains("noi-com-dien", "noi-chien-khong-dau", "lo-nuong", "lo-vi-song", "noi-ap-suat", "may-xay",
                        "chao-chong-dinh");
        assertThat(slugs("SELECT slug FROM tags WHERE kind = 'TAG'"))
                .contains("mon-nhanh", "it-dau-mo", "cho-be", "an-kieng");
        assertThat(slugs("SELECT slug FROM cuisines"))
                .contains("viet-nam", "trung-hoa", "nhat-ban", "han-quoc", "thai-lan", "au-my");
        assertThat(jdbc.queryForObject("SELECT name FROM tags WHERE kind = 'METHOD' AND slug = 'luoc'", String.class))
                .isEqualTo("Luộc");
        assertThat(jdbc.queryForObject("SELECT name FROM cuisines WHERE slug = 'viet-nam'", String.class))
                .isEqualTo("Việt Nam");
    }

    @Test
    void seedIsAppliedByFlywayAsRepeatable() {
        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM flyway_schema_history
                WHERE script = 'R__seed_recipe_taxonomy.sql' AND success
                """, Integer.class)).isEqualTo(1);
    }

    @Test
    void runningTheSeedTwiceChangesNothing() {
        List<Map<String, Object>> tagsBefore = jdbc.queryForList("SELECT id, kind, slug, name FROM tags ORDER BY id");
        List<Map<String, Object>> cuisinesBefore = jdbc.queryForList("SELECT id, slug, name FROM cuisines ORDER BY id");

        ResourceDatabasePopulator populator = new ResourceDatabasePopulator(new ClassPathResource(SEED));
        populator.execute(dataSource);
        populator.execute(dataSource);

        assertThat(jdbc.queryForList("SELECT id, kind, slug, name FROM tags ORDER BY id")).isEqualTo(tagsBefore);
        assertThat(jdbc.queryForList("SELECT id, slug, name FROM cuisines ORDER BY id")).isEqualTo(cuisinesBefore);
    }

    private List<String> slugs(String sql) {
        return jdbc.queryForList(sql, String.class);
    }
}
