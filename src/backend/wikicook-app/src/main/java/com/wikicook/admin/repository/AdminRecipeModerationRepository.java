package com.wikicook.admin.repository;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.admin.dto.ModerationQueueItemDto;
import com.wikicook.admin.dto.PublishedRecipeItemDto;
import com.wikicook.admin.dto.RecipeModerationDetailDto;
import com.wikicook.admin.dto.RecipeModerationDetailDto.IngredientLineDto;
import com.wikicook.admin.dto.RecipeModerationDetailDto.RevisionDiffItemDto;
import com.wikicook.admin.dto.RecipeModerationDetailDto.StepDetailDto;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * JDBC repository for recipe moderation queue, full inspection preview, diff generation, and OCC-guarded
 * status transitions ({@code V202}, {@code V203}, {@code research.md} R1).
 *
 * <p>Deliberately avoids modifying {@code com.wikicook.recipe.domain.Recipe} to prevent merge conflicts with
 * feature {@code 060-recipe-editor}.
 */
@Repository
public class AdminRecipeModerationRepository {

    private final NamedParameterJdbcTemplate jdbc;
    private final ObjectMapper json;

    public AdminRecipeModerationRepository(NamedParameterJdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    public List<ModerationQueueItemDto> findPendingQueue(long viewerId, int page, int size) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("viewerId", viewerId)
                .addValue("limit", size)
                .addValue("offset", (long) page * size);

        return jdbc.query("""
                SELECT r.id,
                       COALESCE(r.title, 'Công thức chưa đặt tên') AS title,
                       r.author_id,
                       COALESCE(u.display_name, 'Người dùng đã xóa') AS author_display_name,
                       COALESCE(cu.name, '') AS cuisine_name,
                       COALESCE(cat.name, '') AS category_name,
                       COALESCE(m.external_url,
                                CASE WHEN m.storage_key IS NOT NULL THEN '/api/v1/media/' || m.storage_key END) AS cover_url,
                       COALESCE(rev.submitted_at, r.submitted_at, r.created_at) AS effective_submitted_at,
                       r.version,
                       rev.id AS pending_revision_id,
                       rev.version AS pending_revision_version,
                       (rev.id IS NOT NULL OR EXISTS (
                           SELECT 1 FROM recipe_status_history h
                            WHERE h.recipe_id = r.id
                              AND h.to_status IN ('REVISION_REQUESTED', 'REJECTED')
                       )) AS resubmitted,
                       (r.author_id IS NOT NULL AND r.author_id = :viewerId) AS own_submission
                  FROM recipes r
                  LEFT JOIN users u ON u.id = r.author_id
                  LEFT JOIN cuisines cu ON cu.id = r.cuisine_id
                  LEFT JOIN categories cat ON cat.id = r.category_id
                  LEFT JOIN recipe_media m ON m.recipe_id = r.id AND m.role = 'COVER'
                  LEFT JOIN recipe_revisions rev ON rev.recipe_id = r.id AND rev.status = 'PENDING'
                 WHERE r.status = 'PENDING'
                    OR (r.status = 'PUBLISHED' AND rev.id IS NOT NULL)
                 ORDER BY COALESCE(rev.submitted_at, r.submitted_at, r.created_at) ASC, r.id ASC
                 LIMIT :limit OFFSET :offset
                """, params, (rs, rowNum) -> {
            Timestamp ts = rs.getTimestamp("effective_submitted_at");
            return new ModerationQueueItemDto(
                    rs.getLong("id"),
                    rs.getString("title"),
                    (Long) rs.getObject("author_id"),
                    rs.getString("author_display_name"),
                    rs.getString("cuisine_name"),
                    rs.getString("category_name"),
                    rs.getString("cover_url"),
                    ts != null ? ts.toInstant() : Instant.now(),
                    rs.getInt("version"),
                    (Long) rs.getObject("pending_revision_id"),
                    rs.getObject("pending_revision_version", Integer.class),
                    rs.getBoolean("resubmitted"),
                    rs.getBoolean("own_submission"));
        });
    }

    public long countPendingQueue() {
        Long count = jdbc.queryForObject("""
                SELECT COUNT(*)
                  FROM recipes r
                  LEFT JOIN recipe_revisions rev ON rev.recipe_id = r.id AND rev.status = 'PENDING'
                 WHERE r.status = 'PENDING'
                    OR (r.status = 'PUBLISHED' AND rev.id IS NOT NULL)
                """, new MapSqlParameterSource(), Long.class);
        return count != null ? count : 0L;
    }

    public Optional<RecipeModerationDetailDto> findModerationDetail(long recipeId, long viewerId) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("recipeId", recipeId)
                .addValue("viewerId", viewerId);

        List<BaseDetailRow> rows = jdbc.query("""
                SELECT r.id,
                       COALESCE(r.title, 'Công thức chưa đặt tên') AS title,
                       r.description,
                       r.author_id,
                       COALESCE(u.display_name, 'Người dùng đã xóa') AS author_display_name,
                       cu.name AS cuisine_name,
                       cat.name AS category_name,
                       r.difficulty,
                       r.prep_time_minutes,
                       r.cook_time_minutes,
                       r.servings,
                       r.video_url,
                       COALESCE(m.external_url,
                                CASE WHEN m.storage_key IS NOT NULL THEN '/api/v1/media/' || m.storage_key END) AS cover_url,
                       r.version,
                       COALESCE(rev.submitted_at, r.submitted_at, r.created_at) AS effective_submitted_at,
                       rev.id AS pending_revision_id,
                       rev.version AS pending_revision_version,
                       rev.content::text AS pending_revision_content,
                       (r.author_id IS NOT NULL AND r.author_id = :viewerId) AS own_submission
                  FROM recipes r
                  LEFT JOIN users u ON u.id = r.author_id
                  LEFT JOIN cuisines cu ON cu.id = r.cuisine_id
                  LEFT JOIN categories cat ON cat.id = r.category_id
                  LEFT JOIN recipe_media m ON m.recipe_id = r.id AND m.role = 'COVER'
                  LEFT JOIN recipe_revisions rev ON rev.recipe_id = r.id AND rev.status = 'PENDING'
                 WHERE r.id = :recipeId
                """, params, (rs, rowNum) -> {
            Timestamp ts = rs.getTimestamp("effective_submitted_at");
            return new BaseDetailRow(
                    rs.getLong("id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    (Long) rs.getObject("author_id"),
                    rs.getString("author_display_name"),
                    rs.getString("cuisine_name"),
                    rs.getString("category_name"),
                    rs.getString("difficulty"),
                    rs.getObject("prep_time_minutes", Integer.class),
                    rs.getObject("cook_time_minutes", Integer.class),
                    rs.getObject("servings", Integer.class),
                    rs.getString("video_url"),
                    rs.getString("cover_url"),
                    rs.getInt("version"),
                    ts != null ? ts.toInstant() : Instant.now(),
                    (Long) rs.getObject("pending_revision_id"),
                    rs.getObject("pending_revision_version", Integer.class),
                    rs.getString("pending_revision_content"),
                    rs.getBoolean("own_submission"));
        });

        if (rows.isEmpty()) {
            return Optional.empty();
        }
        BaseDetailRow row = rows.getFirst();

        MapSqlParameterSource recipeParam = new MapSqlParameterSource("recipeId", recipeId);

        List<IngredientLineDto> ingredients = jdbc.query("""
                SELECT ri.ingredient_id,
                       i.name AS ingredient_name,
                       i.status AS ingredient_status,
                       ri.group_name,
                       ri.quantity,
                       ri.amount_text,
                       un.name_vi AS unit_name,
                       ri.note,
                       ri.is_optional
                  FROM recipe_ingredients ri
                  JOIN ingredients i ON i.id = ri.ingredient_id
                  JOIN units un ON un.id = ri.unit_id
                 WHERE ri.recipe_id = :recipeId
                 ORDER BY ri.position ASC
                """, recipeParam, (rs, i) -> new IngredientLineDto(
                rs.getLong("ingredient_id"),
                rs.getString("ingredient_name"),
                rs.getString("ingredient_status"),
                rs.getString("group_name"),
                formatQuantityText(rs.getBigDecimal("quantity"), rs.getString("amount_text")),
                rs.getString("unit_name"),
                rs.getString("note"),
                rs.getBoolean("is_optional")));

        Map<Long, List<String>> stepMediaByStepId = new LinkedHashMap<>();
        jdbc.query("""
                SELECT step_id,
                       COALESCE(external_url,
                                CASE WHEN storage_key IS NOT NULL THEN '/api/v1/media/' || storage_key END) AS media_url
                  FROM recipe_media
                 WHERE recipe_id = :recipeId
                   AND role = 'STEP'
                   AND step_id IS NOT NULL
                 ORDER BY step_id ASC, position ASC
                """, recipeParam, rs -> {
            long stepId = rs.getLong("step_id");
            String url = rs.getString("media_url");
            if (url != null) {
                stepMediaByStepId.computeIfAbsent(stepId, k -> new ArrayList<>()).add(url);
            }
        });

        List<StepDetailDto> steps = jdbc.query("""
                SELECT id, position, title, content, timer_seconds
                  FROM recipe_steps
                 WHERE recipe_id = :recipeId
                 ORDER BY position ASC
                """, recipeParam, (rs, i) -> {
            long stepId = rs.getLong("id");
            return new StepDetailDto(
                    rs.getInt("position"),
                    rs.getString("title"),
                    rs.getString("content"),
                    rs.getObject("timer_seconds", Integer.class),
                    stepMediaByStepId.getOrDefault(stepId, List.of()));
        });

        List<String> tags = jdbc.queryForList("""
                SELECT t.name
                  FROM recipe_tags rt
                  JOIN tags t ON t.id = rt.tag_id
                 WHERE rt.recipe_id = :recipeId
                 ORDER BY t.kind ASC, t.position ASC, t.name ASC
                """, recipeParam, String.class);

        Integer feedbackRounds = jdbc.queryForObject("""
                SELECT COUNT(*)
                  FROM recipe_status_history
                 WHERE recipe_id = :recipeId
                   AND to_status IN ('REVISION_REQUESTED', 'REJECTED')
                """, recipeParam, Integer.class);
        int submissionCount = 1 + (feedbackRounds != null ? feedbackRounds : 0);

        List<String> messages = jdbc.queryForList("""
                SELECT message
                  FROM recipe_status_history
                 WHERE recipe_id = :recipeId
                   AND message IS NOT NULL
                 ORDER BY created_at DESC, id DESC
                 LIMIT 1
                """, recipeParam, String.class);
        String previousModeratorMessage = messages.isEmpty() ? null : messages.getFirst();

        List<RevisionDiffItemDto> diffs = computeRevisionDiffs(row);

        return Optional.of(new RecipeModerationDetailDto(
                row.id(),
                row.title(),
                row.description(),
                row.authorId(),
                row.authorDisplayName(),
                row.cuisineName(),
                row.categoryName(),
                row.difficulty(),
                row.prepTimeMinutes(),
                row.cookTimeMinutes(),
                row.servings(),
                row.videoUrl(),
                row.coverUrl(),
                ingredients,
                steps,
                tags,
                row.version(),
                row.submittedAt(),
                submissionCount,
                previousModeratorMessage,
                row.pendingRevisionId(),
                row.pendingRevisionVersion(),
                diffs,
                row.ownSubmission()));
    }

    public Optional<RecipeModerationTarget> findTargetState(long recipeId) {
        return jdbc.query("""
                SELECT r.id,
                       r.author_id,
                       r.status,
                       r.version,
                       rev.id AS pending_revision_id,
                       rev.version AS pending_revision_version,
                       rev.content::text AS pending_revision_content
                  FROM recipes r
                  LEFT JOIN recipe_revisions rev ON rev.recipe_id = r.id AND rev.status = 'PENDING'
                 WHERE r.id = :recipeId
                """, new MapSqlParameterSource("recipeId", recipeId), (rs, rowNum) -> new RecipeModerationTarget(
                rs.getLong("id"),
                (Long) rs.getObject("author_id"),
                rs.getString("status"),
                rs.getInt("version"),
                (Long) rs.getObject("pending_revision_id"),
                rs.getObject("pending_revision_version", Integer.class),
                rs.getString("pending_revision_content"))).stream().findFirst();
    }

    public boolean transitionPendingRecipe(long recipeId, int expectedVersion, String nextStatus) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("recipeId", recipeId)
                .addValue("expectedVersion", expectedVersion)
                .addValue("nextStatus", nextStatus);
        int updated = jdbc.update("""
                UPDATE recipes
                   SET status = :nextStatus,
                       published_at = CASE WHEN :nextStatus = 'PUBLISHED' THEN COALESCE(published_at, now()) ELSE published_at END,
                       version = version + 1,
                       updated_at = now()
                 WHERE id = :recipeId
                   AND status = 'PENDING'
                   AND version = :expectedVersion
                """, params);
        return updated == 1;
    }

    public RevisionApprovalOutcome approvePendingRevision(
            long recipeId,
            int expectedRecipeVersion,
            long revisionId,
            int expectedRevisionVersion,
            String revisionContentJson) {
        MapSqlParameterSource revParams = new MapSqlParameterSource()
                .addValue("revisionId", revisionId)
                .addValue("recipeId", recipeId)
                .addValue("expectedRevisionVersion", expectedRevisionVersion);
        int revUpdated = jdbc.update("""
                UPDATE recipe_revisions
                   SET status = 'APPROVED',
                       decided_at = now(),
                       version = version + 1,
                       updated_at = now()
                 WHERE id = :revisionId
                   AND recipe_id = :recipeId
                   AND status = 'PENDING'
                   AND version = :expectedRevisionVersion
                """, revParams);
        if (revUpdated != 1) {
            return new RevisionApprovalOutcome(false, false);
        }

        ParsedRevision parsed = parseRevisionJson(revisionContentJson);
        MapSqlParameterSource recipeParams = new MapSqlParameterSource()
                .addValue("recipeId", recipeId)
                .addValue("expectedVersion", expectedRecipeVersion)
                .addValue("title", parsed.title())
                .addValue("description", parsed.description())
                .addValue("difficulty", parsed.difficulty())
                .addValue("prepTimeMinutes", parsed.prepTimeMinutes())
                .addValue("cookTimeMinutes", parsed.cookTimeMinutes())
                .addValue("servings", parsed.servings());

        int recipeUpdated = jdbc.update("""
                UPDATE recipes
                   SET title = COALESCE(:title, title),
                       description = COALESCE(:description, description),
                       difficulty = COALESCE(:difficulty, difficulty),
                       prep_time_minutes = COALESCE(:prepTimeMinutes, prep_time_minutes),
                       cook_time_minutes = COALESCE(:cookTimeMinutes, cook_time_minutes),
                       servings = COALESCE(:servings, servings),
                       version = version + 1,
                       updated_at = now()
                 WHERE id = :recipeId
                   AND status = 'PUBLISHED'
                   AND version = :expectedVersion
                """, recipeParams);
        if (recipeUpdated != 1) {
            return new RevisionApprovalOutcome(false, false);
        }
        return new RevisionApprovalOutcome(true, parsed.ingredientsOrServingsChanged());
    }

    public boolean transitionPendingRevision(
            long recipeId, long revisionId, int expectedRevisionVersion, String nextRevisionStatus) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("revisionId", revisionId)
                .addValue("recipeId", recipeId)
                .addValue("expectedRevisionVersion", expectedRevisionVersion)
                .addValue("nextStatus", nextRevisionStatus);
        int updated = jdbc.update("""
                UPDATE recipe_revisions
                   SET status = :nextStatus,
                       decided_at = now(),
                       version = version + 1,
                       updated_at = now()
                 WHERE id = :revisionId
                   AND recipe_id = :recipeId
                   AND status = 'PENDING'
                   AND version = :expectedRevisionVersion
                """, params);
        return updated == 1;
    }

    /** Archives a PUBLISHED recipe (used by report takedown and author permanent ban). */
    public boolean archivePublishedRecipe(long recipeId) {
        int updated = jdbc.update("""
                UPDATE recipes
                   SET status = 'ARCHIVED',
                       archived_at = now(),
                       featured_position = NULL,
                       version = version + 1,
                       updated_at = now()
                 WHERE id = :recipeId
                   AND status = 'PUBLISHED'
                """, new MapSqlParameterSource("recipeId", recipeId));
        return updated == 1;
    }

    public List<PublishedRecipeItemDto> findPublishedRecipes(String query, int page, int size) {
        String escaped = (query == null || query.isBlank()) ? null : escapeLike(query.trim());
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("query", escaped, Types.VARCHAR)
                .addValue("limit", size)
                .addValue("offset", (long) page * size);

        return jdbc.query("""
                SELECT r.id,
                       COALESCE(r.title, '') AS title,
                       r.author_id,
                       COALESCE(u.display_name, 'Người dùng đã xóa') AS author_display_name,
                       COALESCE(cu.name, '') AS cuisine_name,
                       COALESCE(cat.name, '') AS category_name,
                       r.rating_avg,
                       r.review_count,
                       r.view_count,
                       r.featured_position,
                       r.version,
                       COALESCE(r.published_at, r.created_at) AS published_at
                  FROM recipes r
                  LEFT JOIN users u ON u.id = r.author_id
                  LEFT JOIN cuisines cu ON cu.id = r.cuisine_id
                  LEFT JOIN categories cat ON cat.id = r.category_id
                 WHERE r.status = 'PUBLISHED'
                   AND (:query IS NULL OR f_unaccent(lower(r.title)) LIKE '%' || f_unaccent(lower(:query)) || '%' ESCAPE '\\')
                 ORDER BY r.published_at DESC NULLS LAST, r.id DESC
                 LIMIT :limit OFFSET :offset
                """, params, (rs, i) -> {
            Timestamp ts = rs.getTimestamp("published_at");
            BigDecimal rating = rs.getBigDecimal("rating_avg");
            return new PublishedRecipeItemDto(
                    rs.getLong("id"),
                    rs.getString("title"),
                    (Long) rs.getObject("author_id"),
                    rs.getString("author_display_name"),
                    rs.getString("cuisine_name"),
                    rs.getString("category_name"),
                    rating != null ? rating : BigDecimal.ZERO,
                    rs.getInt("review_count"),
                    rs.getInt("view_count"),
                    rs.getObject("featured_position", Integer.class),
                    rs.getInt("version"),
                    ts != null ? ts.toInstant() : Instant.now());
        });
    }

    public long countPublishedRecipes(String query) {
        String escaped = (query == null || query.isBlank()) ? null : escapeLike(query.trim());
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("query", escaped, Types.VARCHAR);
        Long count = jdbc.queryForObject("""
                SELECT COUNT(*)
                  FROM recipes r
                 WHERE r.status = 'PUBLISHED'
                   AND (:query IS NULL OR f_unaccent(lower(r.title)) LIKE '%' || f_unaccent(lower(:query)) || '%' ESCAPE '\\')
                """, params, Long.class);
        return count != null ? count : 0L;
    }

    /** Archives a PUBLISHED recipe with Optimistic Concurrency Control (Administrator direct takedown). */
    public boolean archivePublishedRecipe(long recipeId, int expectedVersion) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("recipeId", recipeId)
                .addValue("expectedVersion", expectedVersion);
        int updated = jdbc.update("""
                UPDATE recipes
                   SET status = 'ARCHIVED',
                       archived_at = now(),
                       featured_position = NULL,
                       version = version + 1,
                       updated_at = now()
                 WHERE id = :recipeId
                   AND status = 'PUBLISHED'
                   AND version = :expectedVersion
                """, params);
        return updated == 1;
    }

    public List<Long> rejectPendingRevisionsForRecipe(long recipeId) {
        return jdbc.queryForList("""
                UPDATE recipe_revisions
                   SET status = 'REJECTED',
                       decided_at = now(),
                       version = version + 1,
                       updated_at = now()
                 WHERE recipe_id = :recipeId
                   AND status = 'PENDING'
                RETURNING id
                """, new MapSqlParameterSource("recipeId", recipeId), Long.class);
    }

    private static String escapeLike(String raw) {
        return raw.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    /** Archives all PUBLISHED recipes of a permanently banned author and returns their IDs (UC-100-03 AF 3.1). */
    public List<Long> archiveAllPublishedRecipesByAuthor(long authorId) {
        return jdbc.queryForList("""
                UPDATE recipes
                   SET status = 'ARCHIVED',
                       archived_at = now(),
                       featured_position = NULL,
                       version = version + 1,
                       updated_at = now()
                 WHERE author_id = :authorId
                   AND status = 'PUBLISHED'
                RETURNING id
                """, new MapSqlParameterSource("authorId", authorId), Long.class);
    }

    /** Rejects all PENDING recipes of a permanently banned author and returns their IDs. */
    public List<Long> rejectAllPendingRecipesByAuthor(long authorId) {
        return jdbc.queryForList("""
                UPDATE recipes
                   SET status = 'REJECTED',
                       version = version + 1,
                       updated_at = now()
                 WHERE author_id = :authorId
                   AND status = 'PENDING'
                RETURNING id
                """, new MapSqlParameterSource("authorId", authorId), Long.class);
    }

    /** Rejects all PENDING recipe_revisions belonging to recipes of a permanently banned author. */
    public List<PendingRevisionRef> rejectAllPendingRevisionsByAuthor(long authorId) {
        return jdbc.query("""
                UPDATE recipe_revisions rev
                   SET status = 'REJECTED',
                       decided_at = now(),
                       version = rev.version + 1,
                       updated_at = now()
                  FROM recipes r
                 WHERE rev.recipe_id = r.id
                   AND r.author_id = :authorId
                   AND rev.status = 'PENDING'
                RETURNING rev.id AS revision_id, rev.recipe_id
                """, new MapSqlParameterSource("authorId", authorId),
                (rs, i) -> new PendingRevisionRef(rs.getLong("revision_id"), rs.getLong("recipe_id")));
    }

    public record PendingRevisionRef(long revisionId, long recipeId) {
    }

    public void insertStatusHistory(
            long recipeId, Long revisionId, String fromStatus, String toStatus, long actorId, String message) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("recipeId", recipeId)
                .addValue("revisionId", revisionId)
                .addValue("fromStatus", fromStatus)
                .addValue("toStatus", toStatus)
                .addValue("actorId", actorId)
                .addValue("message", message);
        jdbc.update("""
                INSERT INTO recipe_status_history (recipe_id, revision_id, from_status, to_status, actor_id, message)
                VALUES (:recipeId, :revisionId, :fromStatus, :toStatus, :actorId, :message)
                """, params);
    }

    private List<RevisionDiffItemDto> computeRevisionDiffs(BaseDetailRow row) {
        if (row.pendingRevisionContent() == null || row.pendingRevisionContent().isBlank()) {
            return List.of();
        }
        List<RevisionDiffItemDto> diffs = new ArrayList<>();
        try {
            JsonNode root = json.readTree(row.pendingRevisionContent());
            if (root.hasNonNull("title") && !Objects.equals(root.get("title").asText(), row.title())) {
                diffs.add(new RevisionDiffItemDto(
                        "MODIFY", "Tiêu đề: \"" + row.title() + "\" → \"" + root.get("title").asText() + "\""));
            }
            if (root.has("description") && !Objects.equals(textOrNull(root.get("description")), row.description())) {
                diffs.add(new RevisionDiffItemDto("MODIFY", "Đã cập nhật phần mô tả công thức."));
            }
            if (root.hasNonNull("servings") && !Objects.equals(root.get("servings").asInt(), row.servings())) {
                diffs.add(new RevisionDiffItemDto(
                        "MODIFY", "Khẩu phần: " + row.servings() + " → " + root.get("servings").asInt() + " người"));
            }
            if (root.hasNonNull("cookTimeMinutes")
                    && !Objects.equals(root.get("cookTimeMinutes").asInt(), row.cookTimeMinutes())) {
                diffs.add(new RevisionDiffItemDto(
                        "MODIFY",
                        "Thời gian nấu: " + row.cookTimeMinutes() + " → " + root.get("cookTimeMinutes").asInt() + " phút"));
            }
            if (root.has("ingredients") && root.get("ingredients").isArray()) {
                diffs.add(new RevisionDiffItemDto(
                        "MODIFY", "Cập nhật danh sách nguyên liệu (" + root.get("ingredients").size() + " mục)."));
            }
            if (root.has("steps") && root.get("steps").isArray()) {
                diffs.add(new RevisionDiffItemDto(
                        "MODIFY", "Cập nhật quy trình chế biến (" + root.get("steps").size() + " bước)."));
            }
        } catch (Exception ignored) {
            diffs.add(new RevisionDiffItemDto("MODIFY", "Bản chỉnh sửa nội dung công thức đang chờ duyệt."));
        }
        return diffs;
    }

    private ParsedRevision parseRevisionJson(String contentJson) {
        if (contentJson == null || contentJson.isBlank()) {
            return new ParsedRevision(null, null, null, null, null, null, false);
        }
        try {
            JsonNode root = json.readTree(contentJson);
            String title = textOrNull(root.get("title"));
            String description = textOrNull(root.get("description"));
            String difficulty = textOrNull(root.get("difficulty"));
            Integer prep = intOrNull(root.get("prepTimeMinutes"));
            Integer cook = intOrNull(root.get("cookTimeMinutes"));
            Integer servings = intOrNull(root.get("servings"));
            boolean ingOrServingsChanged = root.has("ingredients") || servings != null;
            return new ParsedRevision(title, description, difficulty, prep, cook, servings, ingOrServingsChanged);
        } catch (Exception e) {
            return new ParsedRevision(null, null, null, null, null, null, false);
        }
    }

    private static String textOrNull(JsonNode node) {
        return node == null || node.isNull() ? null : node.asText();
    }

    private static Integer intOrNull(JsonNode node) {
        return node == null || node.isNull() || !node.isNumber() ? null : node.intValue();
    }

    private static String formatQuantityText(BigDecimal quantity, String amountText) {
        if (amountText != null && !amountText.isBlank()) {
            return amountText.trim();
        }
        if (quantity == null) {
            return null;
        }
        return quantity.stripTrailingZeros().toPlainString();
    }

    public record RecipeModerationTarget(
            long id,
            Long authorId,
            String status,
            int version,
            Long pendingRevisionId,
            Integer pendingRevisionVersion,
            String pendingRevisionContentJson) {
    }

    public record RevisionApprovalOutcome(boolean updated, boolean ingredientsOrServingsChanged) {
    }

    private record BaseDetailRow(
            long id,
            String title,
            String description,
            Long authorId,
            String authorDisplayName,
            String cuisineName,
            String categoryName,
            String difficulty,
            Integer prepTimeMinutes,
            Integer cookTimeMinutes,
            Integer servings,
            String videoUrl,
            String coverUrl,
            int version,
            Instant submittedAt,
            Long pendingRevisionId,
            Integer pendingRevisionVersion,
            String pendingRevisionContent,
            boolean ownSubmission) {
    }

    private record ParsedRevision(
            String title,
            String description,
            String difficulty,
            Integer prepTimeMinutes,
            Integer cookTimeMinutes,
            Integer servings,
            boolean ingredientsOrServingsChanged) {
    }
}
