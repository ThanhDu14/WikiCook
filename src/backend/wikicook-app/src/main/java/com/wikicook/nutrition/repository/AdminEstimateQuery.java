package com.wikicook.nutrition.repository;

import com.wikicook.nutrition.dto.AttemptDto;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * The administrator's reads (FR-023, NFR-009): published recipes with their estimate and their latest attempt, and
 * the attempts of one recipe over 30 days.
 */
@Repository
public class AdminEstimateQuery {

    /** The status shown to the administrator; a hidden estimate is {@code HIDDEN} whatever its state. */
    private static final String DERIVED_STATUS = """
            CASE WHEN n.recipe_id IS NULL THEN 'NO_DATA'
                 WHEN n.is_hidden THEN 'HIDDEN'
                 WHEN n.status = 'CALCULATING' THEN 'CALCULATING'
                 WHEN n.status = 'FAILED' THEN 'FAILED'
                 WHEN n.low_confidence THEN 'LOW_CONFIDENCE'
                 ELSE 'AVAILABLE' END""";

    /** One row of the list before the queue state is added. */
    public record Row(long recipeId, String title, String status, Integer kcal, Instant lastAttemptAt,
                      String lastOutcome, String lastReason, String hiddenReason) {
    }

    public record Page(List<Row> rows, long total) {
    }

    private final NamedParameterJdbcTemplate jdbc;

    public AdminEstimateQuery(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<String> recipeStatus(long recipeId) {
        return jdbc.queryForList("SELECT status FROM recipes WHERE id = :id",
                new MapSqlParameterSource("id", recipeId), String.class).stream().findFirst();
    }

    /**
     * @param status derived status to keep, or {@code null}
     * @param query  part of the title, accents and case ignored, or {@code null}
     */
    public Page list(String status, String query, int page, int size) {
        MapSqlParameterSource params = new MapSqlParameterSource("status", status)
                .addValue("q", query == null || query.isBlank() ? null : escapeLike(query.trim()))
                .addValue("limit", size)
                .addValue("offset", (long) page * size);
        String from = """
                  FROM recipes r
                  LEFT JOIN recipe_nutrition n ON n.recipe_id = r.id
                  LEFT JOIN LATERAL (SELECT a.created_at, a.outcome, a.reason FROM ai_requests a
                                      WHERE a.recipe_id = r.id AND a.feature = 'NUTRITION'
                                      ORDER BY a.id DESC LIMIT 1) last ON true
                 WHERE r.status = 'PUBLISHED'
                   AND (CAST(:q AS text) IS NULL
                        OR f_unaccent(lower(r.title)) LIKE '%' || f_unaccent(lower(CAST(:q AS text))) || '%' ESCAPE '\\')
                   AND (CAST(:status AS text) IS NULL OR (""" + DERIVED_STATUS + ") = CAST(:status AS text))";
        long total = jdbc.queryForObject("SELECT count(*) " + from, params, Long.class);
        List<Row> rows = jdbc.query("SELECT r.id, r.title, " + DERIVED_STATUS + """
                 AS derived, n.kcal, n.is_hidden, n.status AS n_status, n.hidden_reason,
                       last.created_at, last.outcome, last.reason
                """ + from + " ORDER BY r.title, r.id LIMIT :limit OFFSET :offset", params, AdminEstimateQuery::row);
        return new Page(rows, total);
    }

    /** Newest first, the last 30 days, with the name of the administrator who asked (NFR-009). */
    public List<AttemptDto> attempts(long recipeId) {
        return jdbc.query("""
                SELECT a.created_at, a.trigger, a.outcome, a.called_llm, a.reason, u.display_name
                  FROM ai_requests a
                  LEFT JOIN users u ON u.id = a.actor_id
                 WHERE a.recipe_id = :id AND a.feature = 'NUTRITION' AND a.created_at >= now() - interval '30 days'
                 ORDER BY a.created_at DESC, a.id DESC
                """, new MapSqlParameterSource("id", recipeId), (rs, i) -> new AttemptDto(
                instant(rs, "created_at"), rs.getString("trigger"), rs.getString("outcome"),
                rs.getBoolean("called_llm"), rs.getString("reason"), rs.getString("display_name")));
    }

    private static Row row(ResultSet rs, int i) throws SQLException {
        boolean available = "AVAILABLE".equals(rs.getString("n_status"));
        return new Row(rs.getLong("id"), rs.getString("title"), rs.getString("derived"),
                available ? rs.getObject("kcal", Integer.class) : null, instant(rs, "created_at"),
                rs.getString("outcome"), rs.getString("reason"), rs.getString("hidden_reason"));
    }

    private static Instant instant(ResultSet rs, String column) throws SQLException {
        OffsetDateTime value = rs.getObject(column, OffsetDateTime.class);
        return value == null ? null : value.toInstant();
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
