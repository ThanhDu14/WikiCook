package com.wikicook.collection;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.wikicook.support.AbstractPostgresIT;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/** V502: the constraints of data-model.md on a clean install, and an upgrade of a database that stopped at V501. */
@SpringBootTest
class CollectionsMigrationIT extends AbstractPostgresIT {

    @Autowired
    JdbcTemplate jdbc;

    private long user() {
        return jdbc.queryForObject("INSERT INTO users (email, display_name) VALUES (?, 'M') RETURNING id", Long.class,
                "mig-" + System.nanoTime() + "@example.com");
    }

    private long collection(long userId, String name, boolean isDefault) {
        return jdbc.queryForObject("INSERT INTO collections (user_id, name, is_default) VALUES (?, ?, ?) RETURNING id",
                Long.class, userId, name, isDefault);
    }

    @Test
    @DisplayName("Clean install: unique (user, name ignoring case), one default per user, 1-50 characters")
    void collectionConstraints() {
        long u = user();
        collection(u, "Đã lưu", true);
        collection(u, "Món chay", false);
        assertThatThrownBy(() -> collection(u, "MÓN CHAY ", false)).isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> collection(u, "đã lưu", false)).isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> collection(u, "Khác", true)).isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> collection(u, "x".repeat(51), false)).isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> collection(u, "   ", false)).isInstanceOf(DataIntegrityViolationException.class);
        collection(user(), "Món chay", false);
    }

    @Test
    @DisplayName("Clean install: one row per (collection, recipe) and cascades from collection, recipe and user")
    void itemConstraintsAndCascades() {
        long u = user();
        long c = collection(u, "Đã lưu", true);
        long cuisine = jdbc.queryForObject("INSERT INTO cuisines (name, slug) VALUES ('V', ?) RETURNING id", Long.class, "mig-c-" + u);
        long cat = jdbc.queryForObject("INSERT INTO categories (name, slug) VALUES ('M', ?) RETURNING id", Long.class, "mig-m-" + u);
        long r = jdbc.queryForObject("""
                INSERT INTO recipes (title, cuisine_id, category_id, difficulty, servings, cook_time_minutes, status, published_at)
                VALUES ('Món thử nghiệm', ?, ?, 'EASY', 2, 20, 'PUBLISHED', now()) RETURNING id
                """, Long.class, cuisine, cat);
        jdbc.update("INSERT INTO collection_recipes (collection_id, recipe_id, recipe_name) VALUES (?, ?, 'Món thử nghiệm')", c, r);
        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO collection_recipes (collection_id, recipe_id, recipe_name) VALUES (?, ?, 'x')", c, r))
                .isInstanceOf(DataIntegrityViolationException.class);

        jdbc.update("DELETE FROM recipes WHERE id = ?", r);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM collection_recipes WHERE collection_id = ?", Integer.class, c))
                .isZero();
        jdbc.update("DELETE FROM users WHERE id = ?", u);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM collections WHERE id = ?", Integer.class, c)).isZero();
    }

    @Test
    @DisplayName("Upgrade: a database that stopped at V501 keeps its data and gets the two tables from V502")
    void upgradeFromV501() throws Exception {
        try (PostgreSQLContainer<?> db = new PostgreSQLContainer<>(
                DockerImageName.parse("pgvector/pgvector:pg16").asCompatibleSubstituteFor("postgres"))) {
            db.start();
            Flyway until501 = Flyway.configure().dataSource(db.getJdbcUrl(), db.getUsername(), db.getPassword())
                    .locations("classpath:db/migration").target("501").load();
            until501.migrate();
            try (Connection c = DriverManager.getConnection(db.getJdbcUrl(), db.getUsername(), db.getPassword());
                 Statement s = c.createStatement()) {
                s.execute("INSERT INTO users (email, display_name) VALUES ('old@example.com', 'Cũ')");
                var tables = s.executeQuery("SELECT to_regclass('collections')");
                tables.next();
                assertThat(tables.getString(1)).as("not there at V501").isNull();
            }

            Flyway full = Flyway.configure().dataSource(db.getJdbcUrl(), db.getUsername(), db.getPassword())
                    .locations("classpath:db/migration").outOfOrder(true).load();
            assertThat(full.migrate().success).isTrue();

            try (Connection c = DriverManager.getConnection(db.getJdbcUrl(), db.getUsername(), db.getPassword());
                 Statement s = c.createStatement()) {
                var rs = s.executeQuery("SELECT (SELECT count(*) FROM users WHERE email = 'old@example.com'), "
                        + "to_regclass('collections') IS NOT NULL, to_regclass('collection_recipes') IS NOT NULL, "
                        + "(SELECT version FROM flyway_schema_history WHERE version = '502')");
                rs.next();
                assertThat(rs.getInt(1)).isEqualTo(1);
                assertThat(rs.getBoolean(2)).isTrue();
                assertThat(rs.getBoolean(3)).isTrue();
                assertThat(rs.getString(4)).isEqualTo("502");
            }
        }
    }
}
