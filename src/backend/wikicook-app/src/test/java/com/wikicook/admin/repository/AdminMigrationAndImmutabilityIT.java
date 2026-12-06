package com.wikicook.admin.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.wikicook.aiplanner.support.RecipeFixtures;
import com.wikicook.mealplan.support.MealPlanFixtures;
import com.wikicook.support.AbstractPostgresIT;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * T006: Verifies V503__admin.sql schema additions, constraints, partial unique indexes, and V102 append-only
 * {@code audit_logs} trigger against real PostgreSQL 16 (FR-012, FR-013, FR-014, FR-016, FR-019, NFR-004).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class AdminMigrationAndImmutabilityIT extends AbstractPostgresIT {

    @Autowired
    private JdbcTemplate jdbc;

    private long actorId;
    private long targetUserId;
    private long reporterId;
    private long recipeId;
    private long reviewId;

    @BeforeEach
    void setUp() {
        MealPlanFixtures mf = new MealPlanFixtures(jdbc);
        actorId = mf.user();
        targetUserId = mf.user();
        reporterId = mf.user();

        RecipeFixtures rf = new RecipeFixtures(jdbc);
        recipeId = rf.publishedRecipe("Phở bò tái chín " + UUID.randomUUID().toString().substring(0, 8), "Thịt bò");

        reviewId = jdbc.queryForObject("""
                INSERT INTO reviews (recipe_id, user_id, rating, comment, status)
                VALUES (?, ?, 4, 'Nước dùng đậm đà vừa miệng!', 'VISIBLE')
                RETURNING id
                """, Long.class, recipeId, targetUserId);
    }

    @Test
    @DisplayName("(a) moderation_actions enforces single target (num_nonnulls = 1) and valid action codes")
    void moderationActionsEnforcesSingleTargetAndActionCheck() {
        Long warnId = jdbc.queryForObject("""
                INSERT INTO moderation_actions (actor_id, target_user_id, action, reason)
                VALUES (?, ?, 'WARN', 'Cảnh cáo spam bình luận')
                RETURNING id
                """, Long.class, actorId, targetUserId);
        assertThat(warnId).isNotNull();

        Long hideId = jdbc.queryForObject("""
                INSERT INTO moderation_actions (actor_id, review_id, action, reason)
                VALUES (?, ?, 'HIDE', 'Ẩn đánh giá vi phạm')
                RETURNING id
                """, Long.class, actorId, reviewId);
        assertThat(hideId).isNotNull();

        // Zero targets -> rejected by chk_moderation_actions_single_target
        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO moderation_actions (actor_id, action, reason)
                VALUES (?, 'WARN', 'Không có đích')
                """, actorId))
                .isInstanceOf(DataIntegrityViolationException.class);

        // Two targets -> rejected by chk_moderation_actions_single_target
        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO moderation_actions (actor_id, review_id, target_user_id, action, reason)
                VALUES (?, ?, ?, 'HIDE', 'Hai đích cùng lúc')
                """, actorId, reviewId, targetUserId))
                .isInstanceOf(DataIntegrityViolationException.class);

        // Invalid action -> rejected by action IN ('HIDE', 'UNHIDE', 'DELETE', 'WARN')
        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO moderation_actions (actor_id, target_user_id, action, reason)
                VALUES (?, ?, 'BAN', 'Sai mã hành động')
                """, actorId, targetUserId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("(b) ingredients.is_active defaults to true and recipes.view_count >= 0")
    void ingredientsIsActiveAndRecipesViewCountConstraints() {
        String name = "Ngò gai " + UUID.randomUUID().toString().substring(0, 8);
        Long ingredientId = jdbc.queryForObject("""
                INSERT INTO ingredients (name, name_normalized, kind)
                VALUES (?, f_unaccent(lower(trim(?))), 'PLANT')
                RETURNING id
                """, Long.class, name, name);

        Boolean isActive = jdbc.queryForObject(
                "SELECT is_active FROM ingredients WHERE id = ?", Boolean.class, ingredientId);
        assertThat(isActive).isTrue();

        Integer viewCount = jdbc.queryForObject(
                "SELECT view_count FROM recipes WHERE id = ?", Integer.class, recipeId);
        assertThat(viewCount).isZero();

        jdbc.update("UPDATE recipes SET view_count = 42 WHERE id = ?", recipeId);
        assertThat(jdbc.queryForObject("SELECT view_count FROM recipes WHERE id = ?", Integer.class, recipeId))
                .isEqualTo(42);

        assertThatThrownBy(() -> jdbc.update("UPDATE recipes SET view_count = -1 WHERE id = ?", recipeId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("(c) uq_reports_recipe_reporter and uq_reports_user_reporter prevent duplicate reports")
    void partialUniqueIndexesBlockDuplicateRecipeAndUserReports() {
        jdbc.update("""
                INSERT INTO reports (reporter_id, recipe_id, reason, status)
                VALUES (?, ?, 'SPAM', 'OPEN')
                """, reporterId, recipeId);

        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO reports (reporter_id, recipe_id, reason, status)
                VALUES (?, ?, 'COPYRIGHT', 'OPEN')
                """, reporterId, recipeId))
                .isInstanceOf(DuplicateKeyException.class);

        jdbc.update("""
                INSERT INTO reports (reporter_id, reported_user_id, reason, status)
                VALUES (?, ?, 'OFFENSIVE', 'OPEN')
                """, reporterId, targetUserId);

        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO reports (reporter_id, reported_user_id, reason, status)
                VALUES (?, ?, 'SPAM', 'OPEN')
                """, reporterId, targetUserId))
                .isInstanceOf(DuplicateKeyException.class);
    }

    @Test
    @DisplayName("(d) chk_recipes_featured_position allows NULL and 1..10, rejecting 0 and 11")
    void featuredPositionCheckConstraintEnforcesRangeOneToTen() {
        // Clear any existing featured recipe at position 10 in shared test DB before testing range boundaries
        jdbc.update("UPDATE recipes SET featured_position = NULL WHERE featured_position IN (1, 10)");

        jdbc.update("UPDATE recipes SET featured_position = 1 WHERE id = ?", recipeId);
        assertThat(jdbc.queryForObject("SELECT featured_position FROM recipes WHERE id = ?", Integer.class, recipeId))
                .isEqualTo(1);

        jdbc.update("UPDATE recipes SET featured_position = 10 WHERE id = ?", recipeId);
        assertThat(jdbc.queryForObject("SELECT featured_position FROM recipes WHERE id = ?", Integer.class, recipeId))
                .isEqualTo(10);

        assertThatThrownBy(() -> jdbc.update("UPDATE recipes SET featured_position = 0 WHERE id = ?", recipeId))
                .isInstanceOf(DataIntegrityViolationException.class);

        assertThatThrownBy(() -> jdbc.update("UPDATE recipes SET featured_position = 11 WHERE id = ?", recipeId))
                .isInstanceOf(DataIntegrityViolationException.class);

        jdbc.update("UPDATE recipes SET featured_position = NULL WHERE id = ?", recipeId);
        assertThat(jdbc.queryForObject("SELECT featured_position FROM recipes WHERE id = ?", Integer.class, recipeId))
                .isNull();
    }

    @Test
    @DisplayName("(e) trg_audit_logs_append_only rejects both UPDATE and DELETE on audit_logs")
    void auditLogsAppendOnlyTriggerRejectsUpdateAndDelete() {
        Long auditId = jdbc.queryForObject("""
                INSERT INTO audit_logs (actor_id, action, target_type, target_id, details)
                VALUES (?, 'RECIPE_APPROVED', 'RECIPE', ?, '{"beforeStatus":"PENDING","afterStatus":"PUBLISHED"}'::jsonb)
                RETURNING id
                """, Long.class, actorId, recipeId);
        assertThat(auditId).isNotNull();

        assertThatThrownBy(() -> jdbc.update(
                "UPDATE audit_logs SET action = 'TAMPERED' WHERE id = ?", auditId))
                .isInstanceOf(DataAccessException.class)
                .hasMessageContaining("audit_logs is append-only and cannot be updated or deleted");

        assertThatThrownBy(() -> jdbc.update(
                "DELETE FROM audit_logs WHERE id = ?", auditId))
                .isInstanceOf(DataAccessException.class)
                .hasMessageContaining("audit_logs is append-only and cannot be updated or deleted");
    }
}
