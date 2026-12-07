package com.wikicook.admin.repository;

import com.wikicook.admin.dto.PopularRecipeRowDto;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Read-only JDBC aggregation repository for operational KPIs and popular recipes on {@code AD01-Dashboard}
 * ({@code US6}, {@code UC-100-06}, {@code NFR-002}).
 */
@Repository
public class AdminDashboardRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public AdminDashboardRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public ScalarKpiSnapshot loadScalarKpis() {
        return jdbc.queryForObject("""
                SELECT (SELECT COUNT(*)
                          FROM recipes
                         WHERE status = 'PUBLISHED') AS published_recipes,
                       (SELECT COUNT(*)
                          FROM recipes
                         WHERE status = 'PUBLISHED'
                           AND published_at >= now() - interval '7 days') AS published_recipes_week,
                       (SELECT COUNT(*)
                          FROM recipes r
                          LEFT JOIN recipe_revisions rev ON rev.recipe_id = r.id AND rev.status = 'PENDING'
                         WHERE r.status = 'PENDING'
                            OR (r.status = 'PUBLISHED' AND rev.id IS NOT NULL)) AS pending_recipes,
                       (SELECT MIN(COALESCE(rev.submitted_at, r.submitted_at, r.created_at))
                          FROM recipes r
                          LEFT JOIN recipe_revisions rev ON rev.recipe_id = r.id AND rev.status = 'PENDING'
                         WHERE r.status = 'PENDING'
                            OR (r.status = 'PUBLISHED' AND rev.id IS NOT NULL)) AS oldest_pending_submitted_at,
                       (SELECT COUNT(*)
                          FROM users
                         WHERE is_system = false) AS total_users,
                       (SELECT COUNT(*)
                          FROM users
                         WHERE is_system = false
                           AND created_at >= now() - interval '7 days') AS new_users_week,
                       (SELECT COUNT(*)
                          FROM reports
                         WHERE status = 'OPEN') AS open_reports,
                       (SELECT COUNT(DISTINCT u.id)
                          FROM users u
                          LEFT JOIN user_sessions us ON us.user_id = u.id
                         WHERE u.is_system = false
                           AND (us.last_activity_at >= now() - interval '7 days'
                                OR u.last_sign_in_at >= now() - interval '7 days')) AS active_users_7d,
                       ((SELECT COUNT(*) FROM reviews WHERE status = 'VISIBLE')
                        + (SELECT COUNT(*) FROM cooksnaps WHERE status = 'VISIBLE')) AS total_reviews_cooksnaps,
                       (SELECT COALESCE(ROUND(AVG(rating)::numeric, 2), 0.00)
                          FROM reviews
                         WHERE status = 'VISIBLE') AS platform_avg_rating,
                       (SELECT COUNT(*)
                          FROM ingredients
                         WHERE status = 'PROPOSED') AS proposed_ingredients
                """, new MapSqlParameterSource(), (rs, i) -> {
            Timestamp oldestTs = rs.getTimestamp("oldest_pending_submitted_at");
            BigDecimal avgRating = rs.getBigDecimal("platform_avg_rating");
            return new ScalarKpiSnapshot(
                    rs.getLong("published_recipes"),
                    rs.getLong("published_recipes_week"),
                    rs.getLong("pending_recipes"),
                    oldestTs != null ? oldestTs.toInstant() : null,
                    rs.getLong("total_users"),
                    rs.getLong("new_users_week"),
                    rs.getLong("open_reports"),
                    rs.getLong("active_users_7d"),
                    rs.getLong("total_reviews_cooksnaps"),
                    avgRating != null ? avgRating : new BigDecimal("0.00"),
                    rs.getLong("proposed_ingredients"));
        });
    }

    public List<PopularRecipeRowDto> loadTopPopularRecipes(int limit) {
        return jdbc.query("""
                SELECT r.id,
                       COALESCE(r.title, '') AS title,
                       r.review_count,
                       r.rating_avg,
                       r.view_count
                  FROM recipes r
                 WHERE r.status = 'PUBLISHED'
                 ORDER BY r.review_count DESC, r.rating_avg DESC, r.view_count DESC, r.id ASC
                 LIMIT :limit
                """, new MapSqlParameterSource("limit", limit), (rs, i) -> {
            BigDecimal rating = rs.getBigDecimal("rating_avg");
            return new PopularRecipeRowDto(
                    rs.getLong("id"),
                    rs.getString("title"),
                    rs.getInt("review_count"),
                    rating != null ? rating : new BigDecimal("0.00"),
                    rs.getInt("view_count"));
        });
    }

    public record ScalarKpiSnapshot(
            long publishedRecipes,
            long publishedRecipesThisWeek,
            long pendingRecipes,
            Instant oldestPendingSubmittedAt,
            long totalUsers,
            long newUsersThisWeek,
            long openReports,
            long activeUsers7d,
            long totalReviewsAndCooksnaps,
            BigDecimal platformAverageRating,
            long proposedIngredients) {
    }
}
