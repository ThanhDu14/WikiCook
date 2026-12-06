package com.wikicook.admin.repository;

import com.wikicook.admin.dto.AdminUserDossierDto.InfractionHistoryItemDto;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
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
 * Read-only JDBC repository for user governance search, violation dossier ({@code AD07}), and decoupled
 * audit actor display-name lookup ({@code AD10}).
 */
@Repository
public class AdminUserQueryRepository {

    private static final String USER_FILTER_PREDICATES = """
            WHERE u.is_system = false
              AND (:role IS NULL OR u.role = :role)
              AND (:status IS NULL OR u.status = :status)
              AND (:query IS NULL
                   OR f_unaccent(lower(u.display_name)) LIKE '%' || f_unaccent(lower(:query)) || '%' ESCAPE '\\'
                   OR split_part(u.email, '@', 1) LIKE lower(:query) || '%' ESCAPE '\\')
            """;

    private final NamedParameterJdbcTemplate jdbc;

    public AdminUserQueryRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<RawUserRow> searchUsers(String query, Role role, AccountStatus status, int page, int size) {
        MapSqlParameterSource params = filterParams(query, role, status)
                .addValue("limit", size)
                .addValue("offset", (long) page * size);

        String sql = """
                SELECT u.id,
                       u.display_name,
                       u.email,
                       u.role,
                       u.status,
                       us.ends_at AS active_sanction_ends_at,
                       u.created_at,
                       (SELECT COUNT(*) FROM recipes r
                         WHERE r.author_id = u.id AND r.status = 'PUBLISHED') AS published_recipe_count
                  FROM users u
                  LEFT JOIN user_suspensions us ON us.user_id = u.id AND us.lifted_at IS NULL
                """ + USER_FILTER_PREDICATES + """
                 ORDER BY u.created_at DESC, u.id DESC
                 LIMIT :limit OFFSET :offset
                """;

        return jdbc.query(sql, params, (rs, i) -> {
            Timestamp endsAt = rs.getTimestamp("active_sanction_ends_at");
            Timestamp createdAt = rs.getTimestamp("created_at");
            return new RawUserRow(
                    rs.getLong("id"),
                    rs.getString("display_name"),
                    rs.getString("email"),
                    rs.getString("role"),
                    rs.getString("status"),
                    endsAt != null ? endsAt.toInstant() : null,
                    createdAt != null ? createdAt.toInstant() : Instant.now(),
                    rs.getLong("published_recipe_count"));
        });
    }

    public long countUsers(String query, Role role, AccountStatus status) {
        Long count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM users u " + USER_FILTER_PREDICATES,
                filterParams(query, role, status),
                Long.class);
        return count != null ? count : 0L;
    }

    public Optional<RawUserDossierHeader> findUserDossierHeader(long userId) {
        MapSqlParameterSource params = new MapSqlParameterSource("userId", userId);
        return jdbc.query("""
                SELECT u.id,
                       u.display_name,
                       u.email,
                       u.role,
                       u.status,
                       (u.email_verified_at IS NOT NULL) AS email_verified,
                       u.created_at,
                       (SELECT COUNT(*) FROM recipes r
                         WHERE r.author_id = u.id AND r.status = 'PUBLISHED') AS published_recipe_count,
                       (SELECT COUNT(*) FROM reviews rv
                         WHERE rv.user_id = u.id AND rv.status = 'VISIBLE') AS review_count,
                       (SELECT COUNT(*)
                          FROM reports rp
                          LEFT JOIN recipes rec ON rec.id = rp.recipe_id
                          LEFT JOIN reviews rev ON rev.id = rp.review_id
                          LEFT JOIN cooksnaps cs ON cs.id = rp.cooksnap_id
                         WHERE rp.status = 'OPEN'
                           AND COALESCE(rec.author_id, rev.user_id, cs.user_id, rp.reported_user_id) = u.id) AS open_report_count,
                       (SELECT COUNT(*) FROM moderation_actions ma
                         WHERE ma.target_user_id = u.id AND ma.action = 'WARN') AS warning_count
                  FROM users u
                 WHERE u.id = :userId
                   AND u.is_system = false
                """, params, (rs, i) -> {
            Timestamp createdAt = rs.getTimestamp("created_at");
            return new RawUserDossierHeader(
                    rs.getLong("id"),
                    rs.getString("display_name"),
                    rs.getString("email"),
                    rs.getString("role"),
                    rs.getString("status"),
                    rs.getBoolean("email_verified"),
                    createdAt != null ? createdAt.toInstant() : Instant.now(),
                    rs.getLong("published_recipe_count"),
                    rs.getLong("review_count"),
                    rs.getLong("open_report_count"),
                    rs.getLong("warning_count"));
        }).stream().findFirst();
    }

    public List<InfractionHistoryItemDto> findUserInfractionHistory(long userId) {
        MapSqlParameterSource params = new MapSqlParameterSource("userId", userId);
        return jdbc.query("""
                SELECT entry_type, kind_or_action, reason, occurred_at, ends_at, lifted_at, lift_reason
                  FROM (
                      SELECT 'MODERATION_ACTION' AS entry_type,
                             ma.action AS kind_or_action,
                             ma.reason,
                             ma.created_at AS occurred_at,
                             NULL::timestamptz AS ends_at,
                             NULL::timestamptz AS lifted_at,
                             NULL::varchar AS lift_reason
                        FROM moderation_actions ma
                        LEFT JOIN reviews rv ON rv.id = ma.review_id
                        LEFT JOIN cooksnaps cs ON cs.id = ma.cooksnap_id
                       WHERE ma.target_user_id = :userId
                          OR rv.user_id = :userId
                          OR cs.user_id = :userId
                      UNION ALL
                      SELECT 'SANCTION' AS entry_type,
                             us.kind AS kind_or_action,
                             us.reason,
                             us.starts_at AS occurred_at,
                             us.ends_at,
                             us.lifted_at,
                             us.lift_reason
                        FROM user_suspensions us
                       WHERE us.user_id = :userId
                  ) combined
                 ORDER BY occurred_at DESC
                """, params, (rs, i) -> {
            Timestamp occurred = rs.getTimestamp("occurred_at");
            Timestamp ends = rs.getTimestamp("ends_at");
            Timestamp lifted = rs.getTimestamp("lifted_at");
            return new InfractionHistoryItemDto(
                    rs.getString("entry_type"),
                    rs.getString("kind_or_action"),
                    rs.getString("reason"),
                    occurred != null ? occurred.toInstant() : Instant.now(),
                    ends != null ? ends.toInstant() : null,
                    lifted != null ? lifted.toInstant() : null,
                    rs.getString("lift_reason"));
        });
    }

    public Map<Long, String> findActorDisplayNamesByIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Map.of();
        }
        Map<Long, String> map = new LinkedHashMap<>();
        jdbc.query(
                "SELECT id, display_name FROM users WHERE id IN (:ids) ORDER BY id ASC",
                new MapSqlParameterSource("ids", ids),
                rs -> {
                    map.put(rs.getLong("id"), rs.getString("display_name"));
                });
        return map;
    }

    private static MapSqlParameterSource filterParams(String query, Role role, AccountStatus status) {
        String escapedQuery = (query == null || query.isBlank()) ? null : escapeLike(query.trim());
        return new MapSqlParameterSource()
                .addValue("query", escapedQuery, Types.VARCHAR)
                .addValue("role", role != null ? role.name() : null, Types.VARCHAR)
                .addValue("status", status != null ? status.name() : null, Types.VARCHAR);
    }

    private static String escapeLike(String raw) {
        return raw.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    public record RawUserRow(
            long id,
            String displayName,
            String email,
            String role,
            String status,
            Instant activeSanctionEndsAt,
            Instant createdAt,
            long publishedRecipeCount) {
    }

    public record RawUserDossierHeader(
            long id,
            String displayName,
            String email,
            String role,
            String status,
            boolean emailVerified,
            Instant createdAt,
            long publishedRecipeCount,
            long reviewCount,
            long openReportCount,
            long warningCount) {
    }
}
