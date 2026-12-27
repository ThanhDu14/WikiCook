package com.wikicook.nutrition.repository;

import com.wikicook.nutrition.domain.DietLabel;
import com.wikicook.nutrition.domain.EstimateValues;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.domain.NutritionStatus;
import com.wikicook.nutrition.domain.RecipeNutrition;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * {@code recipe_nutrition}. Every write that ends an estimate is guarded by the fingerprint the work started with, so a
 * result for an older version of the recipe changes nothing and the caller sees 0 rows (research R5).
 */
@Repository
public class RecipeNutritionRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public RecipeNutritionRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<RecipeNutrition> findById(long recipeId) {
        return jdbc.query("""
                SELECT recipe_id, status, kcal, protein_g, carbs_g, fat_g, diet_labels, low_confidence,
                       excluded_ingredients::text AS excluded_ingredients, input_fingerprint, last_error, is_hidden,
                       hidden_reason, hidden_by, computed_at, created_at, updated_at
                  FROM recipe_nutrition WHERE recipe_id = :id
                """, new MapSqlParameterSource("id", recipeId), (rs, rowNum) -> map(rs)).stream().findFirst();
    }

    /**
     * Starts an estimate for {@code fingerprint}: creates the row, or resets it so the old numbers and labels stop
     * showing at once (US5-1). The admin's hide flag survives (FR-025).
     */
    public void upsertCalculating(long recipeId, String fingerprint) {
        jdbc.update("""
                INSERT INTO recipe_nutrition (recipe_id, status, input_fingerprint)
                VALUES (:id, 'CALCULATING', :fp)
                ON CONFLICT (recipe_id) DO UPDATE
                   SET status = 'CALCULATING', input_fingerprint = EXCLUDED.input_fingerprint,
                       kcal = NULL, protein_g = NULL, carbs_g = NULL, fat_g = NULL, diet_labels = '{}',
                       low_confidence = false, excluded_ingredients = NULL, last_error = NULL, updated_at = now()
                """, new MapSqlParameterSource("id", recipeId).addValue("fp", fingerprint));
    }

    /** @return 1 when stored, 0 when the recipe changed meanwhile (stale result) */
    public int writeResultIfFingerprint(long recipeId, String fingerprint, EstimateValues values, Instant computedAt) {
        MapSqlParameterSource params = new MapSqlParameterSource("id", recipeId)
                .addValue("fp", fingerprint)
                .addValue("kcal", values.kcal())
                .addValue("protein", values.proteinG())
                .addValue("carbs", values.carbsG())
                .addValue("fat", values.fatG())
                .addValue("labels", toArrayLiteral(values.dietLabels()))
                .addValue("low", values.lowConfidence())
                .addValue("excluded", values.excludedJson())
                .addValue("at", computedAt.atOffset(ZoneOffset.UTC), Types.TIMESTAMP_WITH_TIMEZONE);
        return jdbc.update("""
                UPDATE recipe_nutrition
                   SET status = 'AVAILABLE', kcal = :kcal, protein_g = :protein, carbs_g = :carbs, fat_g = :fat,
                       diet_labels = CAST(:labels AS varchar[]), low_confidence = :low,
                       excluded_ingredients = CAST(:excluded AS jsonb), last_error = NULL, computed_at = :at,
                       updated_at = now()
                 WHERE recipe_id = :id AND input_fingerprint = :fp
                """, params);
    }

    /** @return 1 when stored, 0 when the recipe changed meanwhile (stale result) */
    public int markFailedIfFingerprint(long recipeId, String fingerprint, FailureReason reason) {
        return jdbc.update("""
                UPDATE recipe_nutrition SET status = 'FAILED', last_error = :reason, updated_at = now()
                 WHERE recipe_id = :id AND input_fingerprint = :fp
                """, new MapSqlParameterSource("id", recipeId).addValue("fp", fingerprint)
                .addValue("reason", reason.name()));
    }

    /**
     * A failed recalculation of an administrator keeps figures already on show (research R10): only a row without
     * them becomes {@code FAILED}.
     *
     * @return 1 when the row was marked failed, 0 when it kept its figures or changed meanwhile
     */
    public int markFailedUnlessAvailable(long recipeId, String fingerprint, FailureReason reason) {
        return jdbc.update("""
                UPDATE recipe_nutrition SET status = 'FAILED', last_error = :reason, updated_at = now()
                 WHERE recipe_id = :id AND input_fingerprint = :fp AND status <> 'AVAILABLE'
                """, new MapSqlParameterSource("id", recipeId).addValue("fp", fingerprint)
                .addValue("reason", reason.name()));
    }

    /** Hides an estimate everywhere (FR-025); calling it again only updates the reason. @return 0 without a row */
    public int hide(long recipeId, String reason, long actorId) {
        return jdbc.update("""
                UPDATE recipe_nutrition SET is_hidden = true, hidden_reason = :reason, hidden_by = :actor,
                       updated_at = now()
                 WHERE recipe_id = :id
                """, new MapSqlParameterSource("id", recipeId).addValue("reason", reason).addValue("actor", actorId));
    }

    /** @return 0 without a row */
    public int unhide(long recipeId) {
        return jdbc.update("""
                UPDATE recipe_nutrition SET is_hidden = false, hidden_reason = NULL, hidden_by = NULL,
                       updated_at = now()
                 WHERE recipe_id = :id
                """, new MapSqlParameterSource("id", recipeId));
    }

    /** On start-up: work lost with the previous process is failed, never retried (research R4, FR-006). */
    public int markAllCalculatingInterrupted() {
        return jdbc.update("""
                UPDATE recipe_nutrition SET status = 'FAILED', last_error = 'INTERRUPTED', updated_at = now()
                 WHERE status = 'CALCULATING'
                """, new MapSqlParameterSource());
    }

    /** On start-up: an attempt without an ending was running when the process stopped; its row says why it failed. */
    public int closeInterruptedAttempts() {
        return jdbc.update("""
                UPDATE ai_requests SET reason = 'INTERRUPTED'
                 WHERE feature = 'NUTRITION' AND outcome = 'FAILED' AND reason IS NULL
                """, new MapSqlParameterSource());
    }

    /**
     * On start-up: a recalculation asked for in the last 7 days (audit log) that never became an attempt was lost with
     * the in-memory queue. It gets one failed attempt; the AI was not and is not called (FR-006).
     */
    public int recordLostRecalculations() {
        return jdbc.update("""
                INSERT INTO ai_requests (feature, recipe_id, actor_id, trigger, outcome, called_llm, counted, reason)
                SELECT 'NUTRITION', asked.target_id, u.id, 'ADMIN_RECALC', 'FAILED', false, false, 'INTERRUPTED'
                  FROM (SELECT DISTINCT ON (target_id) target_id, actor_id, created_at FROM audit_logs
                         WHERE action = 'NUTRITION_RECALC_REQUESTED' AND created_at >= now() - interval '7 days'
                         ORDER BY target_id, created_at DESC) asked
                  JOIN recipes r ON r.id = asked.target_id
                  LEFT JOIN users u ON u.id = asked.actor_id
                 WHERE NOT EXISTS (SELECT 1 FROM ai_requests a
                                    WHERE a.recipe_id = asked.target_id AND a.feature = 'NUTRITION'
                                      AND a.trigger = 'ADMIN_RECALC' AND a.created_at >= asked.created_at)
                """, new MapSqlParameterSource());
    }

    private static String toArrayLiteral(List<DietLabel> labels) {
        return labels.stream().map(Enum::name).collect(Collectors.joining(",", "{", "}"));
    }

    private static RecipeNutrition map(ResultSet rs) throws SQLException {
        String[] labels = (String[]) rs.getArray("diet_labels").getArray();
        String lastError = rs.getString("last_error");
        return new RecipeNutrition(
                rs.getLong("recipe_id"),
                NutritionStatus.valueOf(rs.getString("status")),
                rs.getObject("kcal", Integer.class),
                rs.getObject("protein_g", Integer.class),
                rs.getObject("carbs_g", Integer.class),
                rs.getObject("fat_g", Integer.class),
                Arrays.stream(labels).map(DietLabel::valueOf).toList(),
                rs.getBoolean("low_confidence"),
                rs.getString("excluded_ingredients"),
                rs.getString("input_fingerprint"),
                lastError == null ? null : FailureReason.valueOf(lastError),
                rs.getBoolean("is_hidden"),
                rs.getString("hidden_reason"),
                rs.getObject("hidden_by", Long.class),
                instant(rs, "computed_at"),
                instant(rs, "created_at"),
                instant(rs, "updated_at"));
    }

    private static Instant instant(ResultSet rs, String column) throws SQLException {
        OffsetDateTime value = rs.getObject(column, OffsetDateTime.class);
        return value == null ? null : value.toInstant();
    }
}
