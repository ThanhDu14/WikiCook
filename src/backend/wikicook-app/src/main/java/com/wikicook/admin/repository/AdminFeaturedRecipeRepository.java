package com.wikicook.admin.repository;

import com.wikicook.admin.dto.CandidateRecipeDto;
import com.wikicook.admin.dto.FeaturedRecipeAdminItemDto;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Native SQL repository for homepage featured recipe curation ({@code US5}, {@code AD09-Featured}).
 *
 * <p>All updates deliberately omit {@code version = version + 1} on {@code recipes} so curating featured slots
 * never causes spurious OCC conflicts for recipe authors or moderators ({@code data-model.md} §1.3).
 */
@Repository
public class AdminFeaturedRecipeRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public AdminFeaturedRecipeRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<FeaturedRecipeAdminItemDto> findFeaturedRecipes() {
        return jdbc.query("""
                SELECT r.id,
                       r.featured_position,
                       COALESCE(r.title, '') AS title,
                       COALESCE(u.display_name, 'Người dùng đã xóa') AS author_display_name,
                       COALESCE(m.external_url,
                                CASE WHEN m.storage_key IS NOT NULL THEN '/api/v1/media/' || m.storage_key END) AS cover_url,
                       r.rating_avg,
                       r.review_count,
                       COALESCE(r.published_at, r.created_at) AS published_at
                  FROM recipes r
                  LEFT JOIN users u ON u.id = r.author_id
                  LEFT JOIN recipe_media m ON m.recipe_id = r.id AND m.role = 'COVER'
                 WHERE r.status = 'PUBLISHED'
                   AND r.featured_position IS NOT NULL
                 ORDER BY r.featured_position ASC
                """, new MapSqlParameterSource(), (rs, i) -> {
            Timestamp ts = rs.getTimestamp("published_at");
            BigDecimal rating = rs.getBigDecimal("rating_avg");
            return new FeaturedRecipeAdminItemDto(
                    rs.getLong("id"),
                    rs.getInt("featured_position"),
                    rs.getString("title"),
                    rs.getString("author_display_name"),
                    rs.getString("cover_url"),
                    rating != null ? rating : BigDecimal.ZERO,
                    rs.getInt("review_count"),
                    ts != null ? ts.toInstant() : Instant.now());
        });
    }

    public List<CandidateRecipeDto> searchCandidates(String query, int limit) {
        String escaped = (query == null || query.isBlank()) ? null : escapeLike(query.trim());
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("query", escaped, Types.VARCHAR)
                .addValue("limit", limit);

        return jdbc.query("""
                SELECT r.id,
                       COALESCE(r.title, '') AS title,
                       COALESCE(u.display_name, 'Người dùng đã xóa') AS author_display_name,
                       r.rating_avg,
                       r.review_count,
                       COALESCE(r.published_at, r.created_at) AS published_at
                  FROM recipes r
                  LEFT JOIN users u ON u.id = r.author_id
                 WHERE r.status = 'PUBLISHED'
                   AND r.featured_position IS NULL
                   AND (:query IS NULL OR f_unaccent(lower(r.title)) LIKE '%' || f_unaccent(lower(:query)) || '%' ESCAPE '\\')
                 ORDER BY r.rating_avg DESC, r.review_count DESC, r.published_at DESC, r.id DESC
                 LIMIT :limit
                """, params, (rs, i) -> {
            Timestamp ts = rs.getTimestamp("published_at");
            BigDecimal rating = rs.getBigDecimal("rating_avg");
            return new CandidateRecipeDto(
                    rs.getLong("id"),
                    rs.getString("title"),
                    rs.getString("author_display_name"),
                    rating != null ? rating : BigDecimal.ZERO,
                    rs.getInt("review_count"),
                    ts != null ? ts.toInstant() : Instant.now());
        });
    }

    public Optional<RecipePinState> findRecipePinState(long recipeId) {
        return jdbc.query(
                        "SELECT id, status, featured_position FROM recipes WHERE id = :id",
                        new MapSqlParameterSource("id", recipeId),
                        (rs, i) -> new RecipePinState(
                                rs.getLong("id"),
                                rs.getString("status"),
                                rs.getObject("featured_position", Integer.class)))
                .stream()
                .findFirst();
    }

    public Map<Long, RecipePinState> findRecipePinStates(Collection<Long> recipeIds) {
        if (recipeIds == null || recipeIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, RecipePinState> result = new LinkedHashMap<>();
        jdbc.query(
                "SELECT id, status, featured_position FROM recipes WHERE id IN (:ids)",
                new MapSqlParameterSource("ids", recipeIds),
                rs -> {
                    long id = rs.getLong("id");
                    result.put(
                            id,
                            new RecipePinState(
                                    id,
                                    rs.getString("status"),
                                    rs.getObject("featured_position", Integer.class)));
                });
        return result;
    }

    public Optional<Long> findOccupantAtPosition(int position) {
        return jdbc.queryForList(
                        "SELECT id FROM recipes WHERE featured_position = :position",
                        new MapSqlParameterSource("position", position),
                        Long.class)
                .stream()
                .findFirst();
    }

    public int countFeatured() {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM recipes WHERE featured_position IS NOT NULL",
                new MapSqlParameterSource(),
                Integer.class);
        return count != null ? count : 0;
    }

    public void clearAllFeaturedPositions() {
        jdbc.update(
                "UPDATE recipes SET featured_position = NULL, updated_at = now() WHERE featured_position IS NOT NULL",
                new MapSqlParameterSource());
    }

    public void updateFeaturedPosition(long recipeId, Integer position) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", recipeId)
                .addValue("position", position, Types.SMALLINT);
        jdbc.update(
                "UPDATE recipes SET featured_position = :position, updated_at = now() WHERE id = :id",
                params);
    }

    private static String escapeLike(String raw) {
        return raw.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    public record RecipePinState(long id, String status, Integer featuredPosition) {
    }
}
