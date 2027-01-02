package com.wikicook.admin.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.admin.domain.RejectionReasonCategory;
import com.wikicook.admin.dto.ApproveRecipeRequest;
import com.wikicook.admin.dto.ArchivePublishedRecipeRequest;
import com.wikicook.admin.dto.BulkModerationRequest;
import com.wikicook.admin.dto.BulkModerationRequest.BulkModerationAction;
import com.wikicook.admin.dto.BulkModerationRequest.BulkRecipeVersionItem;
import com.wikicook.admin.dto.RejectRecipeRequest;
import com.wikicook.admin.dto.RequestRevisionRequest;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import com.wikicook.support.AuthTestSupport.SignedIn;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class AdminModerationControllerIT extends AbstractPostgresIT {

    private static final String BASE_URL = "/api/v1/admin/moderation/recipes";
    private static final byte[] ONE_BY_ONE_PNG = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII=");

    @Autowired
    private MockMvc mvc;

    @Autowired
    private AuthTestSupport support;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private ObjectMapper json;

    private SignedIn moderatorA;
    private SignedIn moderatorB;
    private SignedIn admin;
    private long contributorId;
    private long cuisineId;
    private long categoryId;
    private long unitId;
    private long ingredientId;

    @BeforeEach
    void setUp() {
        support.resetThrottle();
        jdbc.update("DELETE FROM recipe_revisions WHERE status = 'PENDING'");
        jdbc.update("DELETE FROM recipes WHERE status = 'PENDING'");

        moderatorA = support.signedIn(Role.MODERATOR, AccountStatus.ACTIVE, true);
        moderatorB = support.signedIn(Role.MODERATOR, AccountStatus.ACTIVE, true);
        admin = support.signedIn(Role.ADMINISTRATOR, AccountStatus.ACTIVE, true);
        contributorId = support.createUser(Role.CONTRIBUTOR, AccountStatus.ACTIVE, true);

        String suffix = UUID.randomUUID().toString().substring(0, 8);
        cuisineId = jdbc.queryForObject(
                "INSERT INTO cuisines (name, slug) VALUES (?, ?) RETURNING id",
                Long.class, "Việt Nam " + suffix, "vn-" + suffix);
        categoryId = jdbc.queryForObject(
                "INSERT INTO categories (name, slug) VALUES (?, ?) RETURNING id",
                Long.class, "Món nước " + suffix, "mn-" + suffix);
        unitId = jdbc.queryForObject(
                "INSERT INTO units (code, name_vi, unit_type) VALUES (?, 'gam', 'MASS') RETURNING id",
                Long.class, "g-" + suffix);
        String ingName = "Thịt bò thăn " + suffix;
        ingredientId = jdbc.queryForObject("""
                INSERT INTO ingredients (name, name_normalized, kind, status)
                VALUES (?, f_unaccent(lower(trim(?))), 'MEAT', 'APPROVED')
                RETURNING id
                """, Long.class, ingName, ingName);
    }

    private long seedRecipe(long authorId, String title, String status, Instant submittedAt) {
        Long recipeId = jdbc.queryForObject("""
                INSERT INTO recipes (
                    author_id, title, description, cuisine_id, category_id, difficulty,
                    prep_time_minutes, cook_time_minutes, servings, status,
                    submitted_at, published_at, version
                ) VALUES (
                    ?, ?, 'Nước dùng ngọt thanh tự nhiên từ xương ống.', ?, ?, 'MEDIUM',
                    20, 60, 4, ?,
                    ?, CASE WHEN ? = 'PUBLISHED' THEN now() ELSE NULL END, 0
                ) RETURNING id
                """, Long.class, authorId, title, cuisineId, categoryId, status,
                submittedAt != null ? Timestamp.from(submittedAt) : null, status);

        jdbc.update("""
                INSERT INTO recipe_ingredients (recipe_id, ingredient_id, unit_id, quantity, position)
                VALUES (?, ?, ?, 300, 1)
                """, recipeId, ingredientId, unitId);
        jdbc.update("""
                INSERT INTO recipe_steps (recipe_id, position, title, content, timer_seconds)
                VALUES (?, 1, 'Sơ chế', 'Rửa sạch thịt bò và thái lát mỏng.', 120)
                """, recipeId);
        return recipeId;
    }

    @Test
    @DisplayName("@ModeratorOnly: rejects unauthenticated (401) and Member/Contributor (403), permits Moderator/Admin")
    void enforcesModeratorOnlySecurity() throws Exception {
        mvc.perform(get(BASE_URL)).andExpect(status().isUnauthorized());

        SignedIn member = support.signedIn(Role.MEMBER, AccountStatus.ACTIVE, true);
        SignedIn contributor = support.signedIn(Role.CONTRIBUTOR, AccountStatus.ACTIVE, true);
        mvc.perform(get(BASE_URL).header("Authorization", member.bearer())).andExpect(status().isForbidden());
        mvc.perform(get(BASE_URL).header("Authorization", contributor.bearer())).andExpect(status().isForbidden());

        mvc.perform(get(BASE_URL).header("Authorization", moderatorA.bearer())).andExpect(status().isOk());
        mvc.perform(get(BASE_URL).header("Authorization", admin.bearer())).andExpect(status().isOk());
    }

    @Test
    @DisplayName("FIFO ordering, ownSubmission flag, detail preview and pending revision diff")
    void fifoQueueOwnSubmissionFlagAndRevisionDiff() throws Exception {
        Instant base = Instant.now().minusSeconds(3600);
        long oldest = seedRecipe(contributorId, "Bún bò Huế truyền thống", "PENDING", base);
        long own = seedRecipe(moderatorA.userId(), "Phở gà ta lá chanh", "PENDING", base.plusSeconds(60));
        long publishedWithRev = seedRecipe(contributorId, "Cơm tấm sườn nướng", "PUBLISHED", base.minusSeconds(7200));
        long revId = jdbc.queryForObject("""
                INSERT INTO recipe_revisions (recipe_id, status, content, version, submitted_at)
                VALUES (?, 'PENDING', '{"title":"Cơm tấm sườn bì chả","servings":6}'::jsonb, 0, ?)
                RETURNING id
                """, Long.class, publishedWithRev, Timestamp.from(base.plusSeconds(120)));

        String queueJson = mvc.perform(get(BASE_URL).header("Authorization", moderatorA.bearer()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode items = json.readTree(queueJson).get("items");

        assertThat(items).hasSize(3);
        assertThat(items.get(0).get("id").asLong()).isEqualTo(oldest);
        assertThat(items.get(0).get("ownSubmission").asBoolean()).isFalse();
        assertThat(items.get(1).get("id").asLong()).isEqualTo(own);
        assertThat(items.get(1).get("ownSubmission").asBoolean()).isTrue();
        assertThat(items.get(2).get("id").asLong()).isEqualTo(publishedWithRev);
        assertThat(items.get(2).get("pendingRevisionId").asLong()).isEqualTo(revId);

        mvc.perform(get(BASE_URL + "/" + publishedWithRev).header("Authorization", moderatorA.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ingredients[0].quantityText").value("300"))
                .andExpect(jsonPath("$.steps[0].title").value("Sơ chế"))
                .andExpect(jsonPath("$.pendingRevisionId").value(revId))
                .andExpect(jsonPath("$.revisionDiffs").isNotEmpty());
    }

    @Test
    @DisplayName("Approve publishes recipe, reindexes search_vector, writes history & 0%-PII audit log")
    void approvePublishesReindexesSearchVectorAndWritesAudit() throws Exception {
        long recipeId = seedRecipe(contributorId, "Bánh canh cua đồng", "PENDING", Instant.now().minusSeconds(300));

        mvc.perform(post(BASE_URL + "/" + recipeId + "/approve")
                        .header("Authorization", moderatorA.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new ApproveRecipeRequest(0, null, null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.newStatus").value("PUBLISHED"))
                .andExpect(jsonPath("$.newVersion").value(1));

        Boolean hasSearchVector = jdbc.queryForObject(
                "SELECT status = 'PUBLISHED' AND search_vector IS NOT NULL FROM recipes WHERE id = ?",
                Boolean.class, recipeId);
        assertThat(hasSearchVector).isTrue();

        Long historyCount = jdbc.queryForObject(
                "SELECT count(*) FROM recipe_status_history WHERE recipe_id = ? AND to_status = 'PUBLISHED'",
                Long.class, recipeId);
        assertThat(historyCount).isEqualTo(1L);

        String auditDetails = jdbc.queryForObject(
                "SELECT details::text FROM audit_logs WHERE action = 'RECIPE_APPROVED' AND target_id = ?",
                String.class, recipeId);
        assertThat(auditDetails).contains("PUBLISHED").doesNotContain("email").doesNotContain("displayName");
    }

    @Test
    @DisplayName("Reject, Request Revision, Self-Moderation 403 and Invalid Transition 422")
    void rejectRequestRevisionSelfGuardAndInvalidTransition() throws Exception {
        long r1 = seedRecipe(contributorId, "Gỏi cuốn tôm thịt", "PENDING", Instant.now());
        long r2 = seedRecipe(contributorId, "Chả giò rế giòn", "PENDING", Instant.now());
        long own = seedRecipe(moderatorA.userId(), "Món của Moderator", "PENDING", Instant.now());
        long draftId = jdbc.queryForObject(
                "INSERT INTO recipes (author_id, title, status, version) VALUES (?, 'Nháp', 'DRAFT', 0) RETURNING id",
                Long.class, contributorId);

        mvc.perform(post(BASE_URL + "/" + r1 + "/reject")
                        .header("Authorization", moderatorA.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                new RejectRecipeRequest(0, null, null, RejectionReasonCategory.LOW_QUALITY, "Thiếu ảnh các bước"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.newStatus").value("REJECTED"));

        String rejectMsg = jdbc.queryForObject(
                "SELECT message FROM recipe_status_history WHERE recipe_id = ? AND to_status = 'REJECTED'",
                String.class, r1);
        assertThat(rejectMsg).isEqualTo("[Chất lượng thấp] Thiếu ảnh các bước");

        mvc.perform(post(BASE_URL + "/" + r2 + "/request-revision")
                        .header("Authorization", moderatorA.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                new RequestRevisionRequest(0, null, null, "Vui lòng ghi rõ nhiệt độ chiên ngập dầu."))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.newStatus").value("REVISION_REQUESTED"));

        // Self-moderation -> 403 SELF_MODERATION_FORBIDDEN
        mvc.perform(post(BASE_URL + "/" + own + "/approve")
                        .header("Authorization", moderatorA.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new ApproveRecipeRequest(0, null, null))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("SELF_MODERATION_FORBIDDEN"));

        // DRAFT transition -> 422 INVALID_RECIPE_TRANSITION
        mvc.perform(post(BASE_URL + "/" + draftId + "/approve")
                        .header("Authorization", moderatorA.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new ApproveRecipeRequest(0, null, null))))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("INVALID_RECIPE_TRANSITION"));
    }

    @Test
    @DisplayName("SC-006: Two concurrent moderators acting on same recipe yield exactly one 200 and one 409 MODERATION_CONFLICT")
    void concurrentModerationYieldsOne200AndOne409() throws Exception {
        long recipeId = seedRecipe(contributorId, "Lẩu thái hải sản chua cay", "PENDING", Instant.now());
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<MockHttpServletResponse> first = pool.submit(() -> {
                ready.countDown();
                start.await(10, TimeUnit.SECONDS);
                return mvc.perform(post(BASE_URL + "/" + recipeId + "/approve")
                                .header("Authorization", moderatorA.bearer())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json.writeValueAsString(new ApproveRecipeRequest(0, null, null))))
                        .andReturn().getResponse();
            });
            Future<MockHttpServletResponse> second = pool.submit(() -> {
                ready.countDown();
                start.await(10, TimeUnit.SECONDS);
                return mvc.perform(post(BASE_URL + "/" + recipeId + "/reject")
                                .header("Authorization", moderatorB.bearer())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json.writeValueAsString(
                                        new RejectRecipeRequest(0, null, null, RejectionReasonCategory.DUPLICATE, "Trùng"))))
                        .andReturn().getResponse();
            });

            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
            start.countDown();

            MockHttpServletResponse resA = first.get(30, TimeUnit.SECONDS);
            MockHttpServletResponse resB = second.get(30, TimeUnit.SECONDS);

            List<Integer> statuses = List.of(resA.getStatus(), resB.getStatus());
            assertThat(statuses).containsExactlyInAnyOrder(200, 409);

            MockHttpServletResponse conflict = resA.getStatus() == 409 ? resA : resB;
            assertThat(json.readTree(conflict.getContentAsString()).get("code").asText())
                    .isEqualTo("MODERATION_CONFLICT");
        }
    }

    @Test
    @DisplayName("SC-002: Bulk moderation rolls back entire batch when any item has stale version")
    void bulkModerationRollsBackEntireBatchOnConflict() throws Exception {
        long validRecipe = seedRecipe(contributorId, "Mì Quảng tôm thịt", "PENDING", Instant.now());
        long staleRecipe = seedRecipe(contributorId, "Cao lầu Hội An chuẩn vị", "PENDING", Instant.now());

        BulkModerationRequest conflictBatch = new BulkModerationRequest(
                List.of(new BulkRecipeVersionItem(validRecipe, 0), new BulkRecipeVersionItem(staleRecipe, 99)),
                BulkModerationAction.APPROVE,
                null,
                null);

        mvc.perform(post(BASE_URL + "/bulk")
                        .header("Authorization", moderatorA.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(conflictBatch)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("MODERATION_CONFLICT"));

        // First recipe MUST still be PENDING at version 0 due to atomic rollback
        String statusOfFirst = jdbc.queryForObject(
                "SELECT status || ':' || version FROM recipes WHERE id = ?", String.class, validRecipe);
        assertThat(statusOfFirst).isEqualTo("PENDING:0");

        // Valid batch of both at version 0 succeeds atomically
        BulkModerationRequest validBatch = new BulkModerationRequest(
                List.of(new BulkRecipeVersionItem(validRecipe, 0), new BulkRecipeVersionItem(staleRecipe, 0)),
                BulkModerationAction.APPROVE,
                null,
                null);
        mvc.perform(post(BASE_URL + "/bulk")
                        .header("Authorization", moderatorA.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(validBatch)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.processedCount").value(2));
    }

    @Test
    @DisplayName("SCRUM-129 / F04: AD02 and AD03 return /api/v1/media/<key> URLs for uploaded cover and step media that serve image/jpeg")
    void uploadedCoverAndStepMediaUrlsInAd02AndAd03LoadDirectly() throws Exception {
        SignedIn author = support.signedIn(Role.CONTRIBUTOR, AccountStatus.ACTIVE, true);

        String draftJson = mvc.perform(post("/api/v1/recipes")
                        .header("Authorization", author.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("clientDraftId", UUID.randomUUID().toString()))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long recipeId = json.readTree(draftJson).get("id").asLong();

        MockMultipartFile pngFile = new MockMultipartFile("file", "cover.png", "image/png", ONE_BY_ONE_PNG);
        String uploadJson = mvc.perform(multipart("/api/v1/recipes/{id}/cover", recipeId)
                        .file(pngFile)
                        .header("Authorization", author.bearer()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String uploadedCoverUrl = json.readTree(uploadJson).get("coverImageUrl").asText();

        String storageKey = jdbc.queryForObject(
                "SELECT storage_key FROM recipe_media WHERE recipe_id = ? AND role = 'COVER'",
                String.class, recipeId);
        assertThat(storageKey).isNotBlank().endsWith(".jpg");
        String expectedMediaUrl = "/api/v1/media/" + storageKey;
        assertThat(uploadedCoverUrl).isEqualTo(expectedMediaUrl);

        jdbc.update("""
                UPDATE recipes
                   SET title = 'Phở cuốn thịt bò',
                       description = 'Món khai vị thanh mát.',
                       cuisine_id = ?,
                       category_id = ?,
                       difficulty = 'EASY',
                       prep_time_minutes = 15,
                       cook_time_minutes = 15,
                       servings = 4,
                       status = 'PENDING',
                       submitted_at = now()
                 WHERE id = ?
                """, cuisineId, categoryId, recipeId);

        long stepId = jdbc.queryForObject("""
                INSERT INTO recipe_steps (recipe_id, position, title, content, timer_seconds)
                VALUES (?, 1, 'Cuốn phở', 'Trải bánh phở và cuốn đều tay.', 60)
                RETURNING id
                """, Long.class, recipeId);

        jdbc.update("""
                INSERT INTO recipe_media (
                    recipe_id, step_id, role, position, storage_key, content_type, size_bytes, uploaded_by
                ) VALUES (?, ?, 'STEP', 0, ?, 'image/jpeg', ?, ?)
                """, recipeId, stepId, storageKey, ONE_BY_ONE_PNG.length, author.userId());

        // AD02: moderation queue item coverImageUrl
        String queueJson = mvc.perform(get(BASE_URL).header("Authorization", moderatorA.bearer()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode queueItems = json.readTree(queueJson).get("items");
        assertThat(queueItems).hasSize(1);
        assertThat(queueItems.get(0).get("id").asLong()).isEqualTo(recipeId);
        String ad02CoverUrl = queueItems.get(0).get("coverImageUrl").asText();
        assertThat(ad02CoverUrl).isEqualTo(expectedMediaUrl);

        // AD03: moderation detail coverImageUrl and step imageUrls
        String detailJson = mvc.perform(get(BASE_URL + "/" + recipeId).header("Authorization", moderatorA.bearer()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode detail = json.readTree(detailJson);
        String coverImageUrl = detail.get("coverImageUrl").asText();
        String stepImageUrl = detail.get("steps").get(0).get("imageUrls").get(0).asText();
        assertThat(coverImageUrl).isEqualTo(expectedMediaUrl);
        assertThat(stepImageUrl).isEqualTo(expectedMediaUrl);

        // Direct GET on returned URLs serves the cover, stored as JPEG (060 research R7)
        mvc.perform(get(coverImageUrl))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/jpeg"));

        mvc.perform(get(stepImageUrl))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/jpeg"));
    }

    @Test
    @DisplayName("@AdministratorOnly: GET /published filters status=PUBLISHED, searches by title and denies MODERATOR (403)")
    void publishedRecipesEndpointRequiresAdministratorAndFiltersAndSearchesByTitle() throws Exception {
        String tag = "pubtag" + UUID.randomUUID().toString().substring(0, 6);
        long phoId = seedRecipe(contributorId, "Phở bò " + tag, "PUBLISHED", Instant.now().minusSeconds(600));
        long bunId = seedRecipe(contributorId, "Bún chả " + tag, "PUBLISHED", Instant.now().minusSeconds(300));
        long pendingId = seedRecipe(contributorId, "Phở gà chờ duyệt " + tag, "PENDING", Instant.now().minusSeconds(200));
        long archivedId = seedRecipe(contributorId, "Phở cuốn lưu trữ " + tag, "PUBLISHED", Instant.now().minusSeconds(900));
        jdbc.update("UPDATE recipes SET status = 'ARCHIVED', archived_at = now() WHERE id = ?", archivedId);

        mvc.perform(get(BASE_URL + "/published")).andExpect(status().isUnauthorized());
        mvc.perform(get(BASE_URL + "/published").header("Authorization", moderatorA.bearer()))
                .andExpect(status().isForbidden());

        String allPublishedJson = mvc.perform(get(BASE_URL + "/published")
                        .param("q", "")
                        .param("page", "0")
                        .param("size", "50")
                        .header("Authorization", admin.bearer()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode allItems = json.readTree(allPublishedJson).get("items");
        List<Long> returnedIds = new java.util.ArrayList<>();
        allItems.forEach(node -> returnedIds.add(node.get("recipeId").asLong()));
        assertThat(returnedIds).contains(phoId, bunId).doesNotContain(pendingId, archivedId);

        mvc.perform(get(BASE_URL + "/published")
                        .param("q", "pho bo " + tag)
                        .param("page", "0")
                        .param("size", "10")
                        .header("Authorization", admin.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.items[0].recipeId").value(phoId))
                .andExpect(jsonPath("$.items[0].title").value("Phở bò " + tag))
                .andExpect(jsonPath("$.items[0].version").value(0));

        mvc.perform(get(BASE_URL + "/published")
                        .param("q", tag)
                        .param("page", "0")
                        .param("size", "1")
                        .header("Authorization", admin.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.items.length()").value(1));
    }

    @Test
    @DisplayName("@AdministratorOnly: POST /{id}/archive archives PUBLISHED, clears featured, closes pending revision & open reports, reindexes, audits 0%-PII, enforces 403/404/409")
    void archivePublishedRecipeEnforcesRbacOccAndCascadeCleanup() throws Exception {
        long recipeId = seedRecipe(contributorId, "Cơm chiên dương châu đặc biệt", "PUBLISHED", Instant.now().minusSeconds(300));
        long otherPublishedId = seedRecipe(contributorId, "Mì xào hải sản", "PUBLISHED", Instant.now().minusSeconds(200));

        jdbc.update("UPDATE recipes SET featured_position = NULL WHERE featured_position = 10");
        jdbc.update("UPDATE recipes SET featured_position = 10 WHERE id = ?", recipeId);

        long pendingRevId = jdbc.queryForObject("""
                INSERT INTO recipe_revisions (recipe_id, status, content, version, submitted_at)
                VALUES (?, 'PENDING', '{"title":"Cơm chiên bản mới"}'::jsonb, 0, now())
                RETURNING id
                """, Long.class, recipeId);

        long reporterId = support.createUser(Role.MEMBER, AccountStatus.ACTIVE, true);
        long reportId = jdbc.queryForObject("""
                INSERT INTO reports (reporter_id, recipe_id, reason, details, status)
                VALUES (?, ?, 'COPYRIGHT', 'Nội dung sao chép', 'OPEN')
                RETURNING id
                """, Long.class, reporterId, recipeId);

        // MODERATOR -> 403 Forbidden
        mvc.perform(post(BASE_URL + "/" + recipeId + "/archive")
                        .header("Authorization", moderatorA.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new ArchivePublishedRecipeRequest(0, "Moderator không được xóa"))))
                .andExpect(status().isForbidden());

        // Not found -> 404
        mvc.perform(post(BASE_URL + "/999999/archive")
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new ArchivePublishedRecipeRequest(0, "Không tồn tại"))))
                .andExpect(status().isNotFound());

        // Stale expectedVersion -> 409 MODERATION_CONFLICT
        mvc.perform(post(BASE_URL + "/" + otherPublishedId + "/archive")
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new ArchivePublishedRecipeRequest(99, "Sai version"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("MODERATION_CONFLICT"));

        // Valid archive by ADMINISTRATOR -> 200
        mvc.perform(post(BASE_URL + "/" + recipeId + "/archive")
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new ArchivePublishedRecipeRequest(0, "Vi phạm bản quyền"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recipeId").value(recipeId))
                .andExpect(jsonPath("$.newStatus").value("ARCHIVED"))
                .andExpect(jsonPath("$.newVersion").value(1));

        Map<String, Object> row = jdbc.queryForMap(
                "SELECT status, archived_at, featured_position, version FROM recipes WHERE id = ?", recipeId);
        assertThat(row.get("status")).isEqualTo("ARCHIVED");
        assertThat(row.get("archived_at")).isNotNull();
        assertThat(row.get("featured_position")).isNull();
        assertThat(row.get("version")).isEqualTo(1);

        assertThat(jdbc.queryForObject("SELECT status FROM recipe_revisions WHERE id = ?", String.class, pendingRevId))
                .isEqualTo("REJECTED");
        assertThat(jdbc.queryForObject("SELECT status FROM reports WHERE id = ?", String.class, reportId))
                .isEqualTo("RESOLVED");
        assertThat(jdbc.queryForObject(
                "SELECT message FROM recipe_status_history WHERE recipe_id = ? AND to_status = 'ARCHIVED'",
                String.class, recipeId)).isEqualTo("Vi phạm bản quyền");

        String auditDetails = jdbc.queryForObject(
                "SELECT details::text FROM audit_logs WHERE action = 'RECIPE_ARCHIVED' AND target_id = ?",
                String.class, recipeId);
        assertThat(auditDetails)
                .contains("ARCHIVED")
                .contains("Vi phạm bản quyền")
                .doesNotContain("email")
                .doesNotContain("displayName");

        // Archiving already ARCHIVED recipe -> 409 MODERATION_CONFLICT
        mvc.perform(post(BASE_URL + "/" + recipeId + "/archive")
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new ArchivePublishedRecipeRequest(1, "Lưu trữ lại"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("MODERATION_CONFLICT"));
    }
}
