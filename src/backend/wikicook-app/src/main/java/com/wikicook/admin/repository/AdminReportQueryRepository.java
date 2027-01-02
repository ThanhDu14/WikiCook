package com.wikicook.admin.repository;

import com.wikicook.admin.domain.ReportTargetType;
import com.wikicook.admin.dto.ReportDetailDto.SubjectViolationSummaryDto;
import com.wikicook.admin.dto.ReportQueueItemDto;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * JDBC query and batch-resolution repository for community reports ({@code US2}, {@code AD05}–{@code AD06}).
 */
@Repository
public class AdminReportQueryRepository {

    private static final String GROUPED_OPEN_REPORTS_CTE = """
            WITH enriched_open AS (
                SELECT rp.id AS report_id,
                       CASE
                           WHEN rp.recipe_id IS NOT NULL THEN 'RECIPE'
                           WHEN rp.review_id IS NOT NULL THEN 'REVIEW'
                           WHEN rp.cooksnap_id IS NOT NULL THEN 'COOKSNAP'
                           ELSE 'USER'
                       END AS target_type,
                       COALESCE(rp.recipe_id, rp.review_id, rp.cooksnap_id, rp.reported_user_id) AS target_id,
                       rp.reason,
                       rp.created_at,
                       COALESCE(reporter.display_name, 'Thành viên ẩn danh') AS reporter_display_name,
                       CASE
                           WHEN rp.recipe_id IS NOT NULL THEN COALESCE(rec.title, 'Công thức #' || rp.recipe_id)
                           WHEN rp.review_id IS NOT NULL THEN LEFT(COALESCE(rev.comment, 'Đánh giá #' || rp.review_id), 140)
                           WHEN rp.cooksnap_id IS NOT NULL THEN COALESCE(cs.caption, 'Ảnh Cooksnap #' || rp.cooksnap_id)
                           ELSE COALESCE(tu.display_name, 'Người dùng #' || rp.reported_user_id)
                       END AS target_snippet,
                       subj.role AS subject_role,
                       CASE
                           WHEN rp.review_id IS NOT NULL THEN rev.status
                           WHEN rp.cooksnap_id IS NOT NULL THEN cs.status
                           WHEN rp.recipe_id IS NOT NULL THEN rec.status
                           ELSE tu.status
                       END AS current_visibility,
                       COUNT(*) OVER (
                           PARTITION BY rp.recipe_id, rp.review_id, rp.cooksnap_id, rp.reported_user_id
                       ) AS total_open_for_target,
                       ROW_NUMBER() OVER (
                           PARTITION BY rp.recipe_id, rp.review_id, rp.cooksnap_id, rp.reported_user_id
                           ORDER BY rp.created_at ASC, rp.id ASC
                       ) AS rn
                  FROM reports rp
                  LEFT JOIN users reporter ON reporter.id = rp.reporter_id
                  LEFT JOIN recipes rec ON rec.id = rp.recipe_id
                  LEFT JOIN reviews rev ON rev.id = rp.review_id
                  LEFT JOIN cooksnaps cs ON cs.id = rp.cooksnap_id
                  LEFT JOIN users tu ON tu.id = rp.reported_user_id
                  LEFT JOIN users subj ON subj.id = COALESCE(rec.author_id, rev.user_id, cs.user_id, rp.reported_user_id)
                 WHERE rp.status = 'OPEN'
                   AND (:reasonFilter IS NULL OR rp.reason = :reasonFilter)
            ),
            grouped_targets AS (
                SELECT eo.report_id,
                       eo.target_type,
                       eo.target_id,
                       eo.target_snippet,
                       eo.reason,
                       eo.reporter_display_name,
                       eo.created_at,
                       eo.total_open_for_target,
                       (eo.target_type IN ('REVIEW', 'COOKSNAP')
                        AND (eo.total_open_for_target >= 10 OR eo.current_visibility = 'HIDDEN')) AS auto_quarantined
                  FROM enriched_open eo
                 WHERE eo.rn = 1
                   AND (:targetTypeFilter IS NULL OR eo.target_type = :targetTypeFilter)
                   AND (
                       :callerIsAdmin = true
                       OR (
                           (eo.subject_role IS NULL OR eo.subject_role NOT IN ('MODERATOR', 'ADMINISTRATOR'))
                           AND NOT EXISTS (
                               SELECT 1
                                 FROM reports sr
                                 JOIN users srep ON srep.id = sr.reporter_id
                                WHERE sr.status = 'OPEN'
                                  AND srep.role IN ('MODERATOR', 'ADMINISTRATOR')
                                  AND (
                                      (eo.target_type = 'RECIPE' AND sr.recipe_id = eo.target_id)
                                      OR (eo.target_type = 'REVIEW' AND sr.review_id = eo.target_id)
                                      OR (eo.target_type = 'COOKSNAP' AND sr.cooksnap_id = eo.target_id)
                                      OR (eo.target_type = 'USER' AND sr.reported_user_id = eo.target_id)
                                  )
                           )
                       )
                   )
            )
            """;

    private final NamedParameterJdbcTemplate jdbc;

    public AdminReportQueryRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<ReportQueueItemDto> findOpenReportQueue(
            ReportTargetType targetType,
            String reason,
            boolean callerIsAdmin,
            int page,
            int size) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("targetTypeFilter", targetType != null ? targetType.name() : null, java.sql.Types.VARCHAR)
                .addValue("reasonFilter", (reason != null && !reason.isBlank()) ? reason.trim() : null, java.sql.Types.VARCHAR)
                .addValue("callerIsAdmin", callerIsAdmin)
                .addValue("limit", size)
                .addValue("offset", (long) page * size);

        String sql = GROUPED_OPEN_REPORTS_CTE + """
                SELECT report_id,
                       target_type,
                       target_id,
                       target_snippet,
                       reason,
                       reporter_display_name,
                       created_at,
                       total_open_for_target,
                       auto_quarantined
                  FROM grouped_targets
                 ORDER BY auto_quarantined DESC, created_at ASC, report_id ASC
                 LIMIT :limit OFFSET :offset
                """;

        return jdbc.query(sql, params, (rs, i) -> {
            Timestamp ts = rs.getTimestamp("created_at");
            return new ReportQueueItemDto(
                    rs.getLong("report_id"),
                    ReportTargetType.valueOf(rs.getString("target_type")),
                    rs.getLong("target_id"),
                    rs.getString("target_snippet"),
                    rs.getString("reason"),
                    rs.getString("reporter_display_name"),
                    ts != null ? ts.toInstant() : Instant.now(),
                    rs.getLong("total_open_for_target"),
                    rs.getBoolean("auto_quarantined"));
        });
    }

    public long countOpenReportQueue(ReportTargetType targetType, String reason, boolean callerIsAdmin) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("targetTypeFilter", targetType != null ? targetType.name() : null, java.sql.Types.VARCHAR)
                .addValue("reasonFilter", (reason != null && !reason.isBlank()) ? reason.trim() : null, java.sql.Types.VARCHAR)
                .addValue("callerIsAdmin", callerIsAdmin);

        Long count = jdbc.queryForObject(
                GROUPED_OPEN_REPORTS_CTE + "SELECT COUNT(*) FROM grouped_targets", params, Long.class);
        return count != null ? count : 0L;
    }

    public Optional<ReportTargetRecord> findReportRecordById(long reportId) {
        MapSqlParameterSource params = new MapSqlParameterSource("reportId", reportId);
        return jdbc.query("""
                SELECT rp.id AS report_id,
                       rp.status AS report_status,
                       rp.reason,
                       rp.details AS reporter_details,
                       COALESCE(reporter.display_name, 'Thành viên ẩn danh') AS reporter_display_name,
                       rp.created_at,
                       CASE
                           WHEN rp.recipe_id IS NOT NULL THEN 'RECIPE'
                           WHEN rp.review_id IS NOT NULL THEN 'REVIEW'
                           WHEN rp.cooksnap_id IS NOT NULL THEN 'COOKSNAP'
                           ELSE 'USER'
                       END AS target_type,
                       COALESCE(rp.recipe_id, rp.review_id, rp.cooksnap_id, rp.reported_user_id) AS target_id,
                       subj.id AS subject_user_id,
                       COALESCE(subj.display_name, 'Người dùng đã xóa') AS subject_display_name,
                       subj.role AS subject_role,
                       COALESCE(rec.id, rev_rec.id, cs_rec.id) AS context_recipe_id,
                       COALESCE(rec.title, rev_rec.title, cs_rec.title) AS context_recipe_title,
                       rev.rating AS review_rating,
                       CASE
                           WHEN rp.recipe_id IS NOT NULL THEN rec.description
                           WHEN rp.review_id IS NOT NULL THEN rev.comment
                           WHEN rp.cooksnap_id IS NOT NULL THEN cs.caption
                           ELSE subj.bio
                       END AS content_text,
                       CASE
                           WHEN rp.cooksnap_id IS NOT NULL AND cs.storage_key IS NOT NULL
                               THEN '/api/v1/media/cooksnaps/' || cs.storage_key
                           WHEN rp.recipe_id IS NOT NULL
                               THEN COALESCE(cov.external_url,
                                             CASE WHEN cov.storage_key IS NOT NULL THEN '/api/v1/media/' || cov.storage_key END)
                           ELSE NULL
                       END AS media_url,
                       CASE
                           WHEN rp.review_id IS NOT NULL THEN COALESCE(rev.status, 'DELETED')
                           WHEN rp.cooksnap_id IS NOT NULL THEN COALESCE(cs.status, 'DELETED')
                           WHEN rp.recipe_id IS NOT NULL THEN COALESCE(rec.status, 'DELETED')
                           ELSE COALESCE(subj.status, 'DELETED')
                       END AS current_visibility,
                       (SELECT COUNT(*)
                          FROM reports r2
                         WHERE r2.status = 'OPEN'
                           AND r2.recipe_id IS NOT DISTINCT FROM rp.recipe_id
                           AND r2.review_id IS NOT DISTINCT FROM rp.review_id
                           AND r2.cooksnap_id IS NOT DISTINCT FROM rp.cooksnap_id
                           AND r2.reported_user_id IS NOT DISTINCT FROM rp.reported_user_id) AS open_report_count,
                       EXISTS (
                           SELECT 1
                             FROM reports sr
                             JOIN users srep ON srep.id = sr.reporter_id
                            WHERE (sr.status = 'OPEN' OR sr.id = rp.id)
                              AND sr.recipe_id IS NOT DISTINCT FROM rp.recipe_id
                              AND sr.review_id IS NOT DISTINCT FROM rp.review_id
                              AND sr.cooksnap_id IS NOT DISTINCT FROM rp.cooksnap_id
                              AND sr.reported_user_id IS NOT DISTINCT FROM rp.reported_user_id
                              AND srep.role IN ('MODERATOR', 'ADMINISTRATOR')
                       ) AS has_staff_reporter
                  FROM reports rp
                  LEFT JOIN users reporter ON reporter.id = rp.reporter_id
                  LEFT JOIN recipes rec ON rec.id = rp.recipe_id
                  LEFT JOIN recipe_media cov ON cov.recipe_id = rec.id AND cov.role = 'COVER'
                  LEFT JOIN reviews rev ON rev.id = rp.review_id
                  LEFT JOIN recipes rev_rec ON rev_rec.id = rev.recipe_id
                  LEFT JOIN cooksnaps cs ON cs.id = rp.cooksnap_id
                  LEFT JOIN recipes cs_rec ON cs_rec.id = cs.recipe_id
                  LEFT JOIN users subj ON subj.id = COALESCE(rec.author_id, rev.user_id, cs.user_id, rp.reported_user_id)
                 WHERE rp.id = :reportId
                """, params, this::mapReportTargetRecord).stream().findFirst();
    }

    public SubjectViolationSummaryDto loadSubjectViolationSummary(Long subjectUserId) {
        if (subjectUserId == null) {
            return new SubjectViolationSummaryDto(0L, 0L, 0L);
        }
        MapSqlParameterSource params = new MapSqlParameterSource("userId", subjectUserId);
        return jdbc.queryForObject("""
                SELECT (SELECT COUNT(*)
                          FROM moderation_actions ma
                         WHERE ma.target_user_id = :userId
                           AND ma.action = 'WARN') AS warn_count,
                       (SELECT COUNT(*)
                          FROM user_suspensions us
                         WHERE us.user_id = :userId) AS suspension_count,
                       (SELECT COUNT(*)
                          FROM reports rp
                          LEFT JOIN recipes rec ON rec.id = rp.recipe_id
                          LEFT JOIN reviews rev ON rev.id = rp.review_id
                          LEFT JOIN cooksnaps cs ON cs.id = rp.cooksnap_id
                         WHERE rp.status = 'OPEN'
                           AND COALESCE(rec.author_id, rev.user_id, cs.user_id, rp.reported_user_id) = :userId) AS open_reports
                """, params, (rs, i) -> new SubjectViolationSummaryDto(
                rs.getLong("warn_count"),
                rs.getLong("suspension_count"),
                rs.getLong("open_reports")));
    }

    /**
     * Atomically closes all {@code OPEN} reports sharing the same target entity. Returns the number of rows closed
     * ({@code 0} if another moderator concurrently closed them).
     */
    public int batchCloseOpenReportsForTarget(
            ReportTargetType targetType, long targetId, String newStatus, long moderatorId) {
        String targetColumn = switch (targetType) {
            case RECIPE -> "recipe_id";
            case REVIEW -> "review_id";
            case COOKSNAP -> "cooksnap_id";
            case USER -> "reported_user_id";
        };
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("newStatus", newStatus)
                .addValue("moderatorId", moderatorId)
                .addValue("targetId", targetId);

        return jdbc.update(
                "UPDATE reports SET status = :newStatus, handled_by = :moderatorId, handled_at = now() "
                        + "WHERE " + targetColumn + " = :targetId AND status = 'OPEN'",
                params);
    }

    private ReportTargetRecord mapReportTargetRecord(ResultSet rs, int rowNum) throws SQLException {
        Timestamp ts = rs.getTimestamp("created_at");
        ReportTargetType targetType = ReportTargetType.valueOf(rs.getString("target_type"));
        long openCount = rs.getLong("open_report_count");
        String visibility = rs.getString("current_visibility");
        boolean autoQuarantined = (targetType == ReportTargetType.REVIEW || targetType == ReportTargetType.COOKSNAP)
                && (openCount >= 10 || "HIDDEN".equals(visibility));
        return new ReportTargetRecord(
                rs.getLong("report_id"),
                targetType,
                rs.getLong("target_id"),
                rs.getString("report_status"),
                rs.getString("reason"),
                rs.getString("reporter_details"),
                rs.getString("reporter_display_name"),
                ts != null ? ts.toInstant() : Instant.now(),
                openCount,
                autoQuarantined,
                (Long) rs.getObject("subject_user_id"),
                rs.getString("subject_display_name"),
                rs.getString("subject_role"),
                (Long) rs.getObject("context_recipe_id"),
                rs.getString("context_recipe_title"),
                rs.getObject("review_rating", Short.class),
                rs.getString("content_text"),
                rs.getString("media_url"),
                visibility,
                rs.getBoolean("has_staff_reporter"));
    }

    public record ReportTargetRecord(
            long reportId,
            ReportTargetType targetType,
            long targetId,
            String reportStatus,
            String reason,
            String reporterDetails,
            String reporterDisplayName,
            Instant createdAt,
            long openReportCount,
            boolean autoQuarantined,
            Long subjectUserId,
            String subjectDisplayName,
            String subjectRole,
            Long contextRecipeId,
            String contextRecipeTitle,
            Short rating,
            String contentText,
            String mediaUrl,
            String currentVisibility,
            boolean hasStaffReporter) {

        public ReportTargetRecord(
                long reportId,
                ReportTargetType targetType,
                long targetId,
                String reportStatus,
                String reason,
                String reporterDetails,
                String reporterDisplayName,
                Instant createdAt,
                long openReportCount,
                boolean autoQuarantined,
                Long subjectUserId,
                String subjectDisplayName,
                String subjectRole,
                Long contextRecipeId,
                String contextRecipeTitle,
                Short rating,
                String contentText,
                String mediaUrl,
                String currentVisibility) {
            this(reportId, targetType, targetId, reportStatus, reason, reporterDetails, reporterDisplayName,
                    createdAt, openReportCount, autoQuarantined, subjectUserId, subjectDisplayName, subjectRole,
                    contextRecipeId, contextRecipeTitle, rating, contentText, mediaUrl, currentVisibility, false);
        }
    }
}
