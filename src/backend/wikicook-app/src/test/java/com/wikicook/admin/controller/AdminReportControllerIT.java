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
import com.wikicook.admin.domain.ReportResolutionType;
import com.wikicook.admin.dto.ResolveReportRequest;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.review.dto.CreateReportRequest;
import com.wikicook.review.dto.ReportReason;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import com.wikicook.support.AuthTestSupport.SignedIn;
import java.math.BigDecimal;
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
class AdminReportControllerIT extends AbstractPostgresIT {

    private static final String BASE_URL = "/api/v1/admin/reports";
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
    private SignedIn reporter1;
    private long authorId;
    private long reviewerId;
    private long cuisineId;
    private long categoryId;

    @BeforeEach
    void setUp() {
        support.resetThrottle();
        jdbc.update("DELETE FROM reports WHERE status = 'OPEN'");

        moderatorA = support.signedIn(Role.MODERATOR, AccountStatus.ACTIVE, true);
        moderatorB = support.signedIn(Role.MODERATOR, AccountStatus.ACTIVE, true);
        admin = support.signedIn(Role.ADMINISTRATOR, AccountStatus.ACTIVE, true);
        reporter1 = support.signedIn(Role.MEMBER, AccountStatus.ACTIVE, true);
        authorId = support.createUser(Role.CONTRIBUTOR, AccountStatus.ACTIVE, true);
        reviewerId = support.createUser(Role.MEMBER, AccountStatus.ACTIVE, true);

        String suffix = UUID.randomUUID().toString().substring(0, 8);
        cuisineId = jdbc.queryForObject(
                "INSERT INTO cuisines (name, slug) VALUES (?, ?) RETURNING id",
                Long.class, "Miền Trung " + suffix, "mt-" + suffix);
        categoryId = jdbc.queryForObject(
                "INSERT INTO categories (name, slug) VALUES (?, ?) RETURNING id",
                Long.class, "Món bún " + suffix, "mb-" + suffix);
    }

    private long seedPublishedRecipe(long ownerId, String title, int version, Integer featuredPos) {
        if (featuredPos != null) {
            jdbc.update("UPDATE recipes SET featured_position = NULL WHERE featured_position = ?", featuredPos);
        }
        return jdbc.queryForObject("""
                INSERT INTO recipes (
                    author_id, title, description, cuisine_id, category_id, difficulty,
                    prep_time_minutes, cook_time_minutes, servings, status,
                    published_at, version, featured_position
                ) VALUES (
                    ?, ?, 'Mô tả món ăn chuẩn vị', ?, ?, 'EASY',
                    15, 30, 4, 'PUBLISHED',
                    now(), ?, ?
                ) RETURNING id
                """, Long.class, ownerId, title, cuisineId, categoryId, version, featuredPos);
    }

    private long seedReview(long recipeId, long userId, short rating, String comment) {
        long id = jdbc.queryForObject("""
                INSERT INTO reviews (recipe_id, user_id, rating, comment, status)
                VALUES (?, ?, ?, ?, 'VISIBLE')
                RETURNING id
                """, Long.class, recipeId, userId, rating, comment);
        recomputeRecipeRating(recipeId);
        return id;
    }

    private void recomputeRecipeRating(long recipeId) {
        jdbc.update("""
                WITH stats AS (
                    SELECT COALESCE(ROUND(AVG(rating)::numeric, 1), 0.0) AS calc_avg,
                           COUNT(*)::integer AS calc_count
                      FROM reviews
                     WHERE recipe_id = ? AND status = 'VISIBLE'
                )
                UPDATE recipes
                   SET rating_avg = stats.calc_avg,
                       review_count = stats.calc_count
                  FROM stats
                 WHERE recipes.id = ?
                """, recipeId, recipeId);
    }

    @Test
    @DisplayName("4-target reporting (RECIPE, REVIEW, COOKSNAP, USER) & @ModeratorOnly queue filters")
    void fourTargetReportingAndQueueFiltering() throws Exception {
        mvc.perform(get(BASE_URL)).andExpect(status().isUnauthorized());
        mvc.perform(get(BASE_URL).header("Authorization", reporter1.bearer())).andExpect(status().isForbidden());

        long recipeId = seedPublishedRecipe(authorId, "Bún chả cá Quy Nhơn", 1, null);
        long reviewId = seedReview(recipeId, reviewerId, (short) 4, "Bình luận thử nghiệm hợp lệ");
        String storageKey = "cs_" + UUID.randomUUID() + ".webp";
        long cooksnapId = jdbc.queryForObject("""
                INSERT INTO cooksnaps (recipe_id, review_id, user_id, storage_key, content_type, size_bytes, caption, status)
                VALUES (?, ?, ?, ?, 'image/webp', 10240, 'Ảnh thử nghiệm', 'VISIBLE')
                RETURNING id
                """, Long.class, recipeId, reviewId, reviewerId, storageKey);

        CreateReportRequest req = new CreateReportRequest(ReportReason.SPAM, "Báo cáo kiểm thử 4 đích");

        mvc.perform(post("/api/v1/recipes/{id}/reports", recipeId)
                        .header("Authorization", reporter1.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(req)))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/v1/reviews/{id}/reports", reviewId)
                        .header("Authorization", reporter1.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(req)))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/v1/cooksnaps/{id}/reports", cooksnapId)
                        .header("Authorization", reporter1.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(req)))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/v1/users/{id}/reports", reviewerId)
                        .header("Authorization", reporter1.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(req)))
                .andExpect(status().isCreated());

        for (String type : List.of("RECIPE", "REVIEW", "COOKSNAP", "USER")) {
            mvc.perform(get(BASE_URL)
                            .param("targetType", type)
                            .header("Authorization", moderatorA.bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items.length()").value(1))
                    .andExpect(jsonPath("$.items[0].targetType").value(type));
        }
    }

    @Test
    @DisplayName("Auto-quarantine at 10 reports prioritizes item first & DISMISS restores rating_avg without bumping recipes.version")
    void autoQuarantinePrioritizesFirstAndDismissRestoresRatingWithoutVersionBump() throws Exception {
        long recipeId = seedPublishedRecipe(authorId, "Phở bò Nam Định gia truyền", 5, null);
        long goodUser = support.createUser(Role.MEMBER, AccountStatus.ACTIVE, true);
        long badOrTargetedUser = support.createUser(Role.MEMBER, AccountStatus.ACTIVE, true);

        long fiveStarReview = seedReview(recipeId, goodUser, (short) 5, "Nước dùng rất thơm và đậm vị bò!");
        long oneStarReview = seedReview(recipeId, badOrTargetedUser, (short) 1, "Mình nấu thử thấy hơi mặn một chút.");

        // Initial rating_avg = (5 + 1) / 2 = 3.00, review_count = 2, version = 5
        Map<String, Object> before = jdbc.queryForMap(
                "SELECT rating_avg, review_count, version FROM recipes WHERE id = ?", recipeId);
        assertThat(((BigDecimal) before.get("rating_avg")).doubleValue()).isEqualTo(3.0);
        assertThat(before.get("review_count")).isEqualTo(2);
        assertThat(before.get("version")).isEqualTo(5);

        // Submit 1 earlier report on fiveStarReview
        mvc.perform(post("/api/v1/reviews/{id}/reports", fiveStarReview)
                        .header("Authorization", reporter1.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new CreateReportRequest(ReportReason.OTHER, "Report lẻ"))))
                .andExpect(status().isCreated());

        // Submit 10 reports on oneStarReview -> triggers auto-quarantine
        for (int i = 0; i < 10; i++) {
            SignedIn r = support.signedInMember();
            mvc.perform(post("/api/v1/reviews/{id}/reports", oneStarReview)
                            .header("Authorization", r.bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json.writeValueAsString(
                                    new CreateReportRequest(ReportReason.OFFENSIVE, "Report hội đồng #" + i))))
                    .andExpect(status().isCreated());
        }

        // Verify auto-quarantine hid oneStarReview, updated rating_avg to 5.0 without bumping version, and wrote audit_logs
        Map<String, Object> quarantinedRecipe = jdbc.queryForMap(
                "SELECT rating_avg, review_count, version FROM recipes WHERE id = ?", recipeId);
        assertThat(((BigDecimal) quarantinedRecipe.get("rating_avg")).doubleValue()).isEqualTo(5.0);
        assertThat(quarantinedRecipe.get("review_count")).isEqualTo(1);
        assertThat(quarantinedRecipe.get("version")).isEqualTo(5);

        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM audit_logs WHERE action = 'CONTENT_AUTO_QUARANTINED' AND actor_id IS NULL AND target_id = ?",
                Long.class, oneStarReview)).isEqualTo(1L);

        // Auto-quarantined item MUST appear first in queue ahead of earlier 1-report item
        String queueBody = mvc.perform(get(BASE_URL).header("Authorization", moderatorA.bearer()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode items = json.readTree(queueBody).get("items");
        assertThat(items.get(0).get("targetId").asLong()).isEqualTo(oneStarReview);
        assertThat(items.get(0).get("autoQuarantined").asBoolean()).isTrue();
        assertThat(items.get(0).get("openReportCount").asLong()).isEqualTo(10L);
        long quarantinedReportId = items.get(0).get("reportId").asLong();

        // Moderator dismisses false-alarm mass report -> restores VISIBLE and recalculates rating_avg = 3.0 without version bump
        mvc.perform(post(BASE_URL + "/" + quarantinedReportId + "/resolve")
                        .header("Authorization", moderatorA.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                new ResolveReportRequest(ReportResolutionType.DISMISS, "Đánh giá hợp lệ", null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reportStatus").value("DISMISSED"))
                .andExpect(jsonPath("$.batchResolvedCount").value(10));

        assertThat(jdbc.queryForObject("SELECT status FROM reviews WHERE id = ?", String.class, oneStarReview))
                .isEqualTo("VISIBLE");
        Map<String, Object> restoredRecipe = jdbc.queryForMap(
                "SELECT rating_avg, review_count, version FROM recipes WHERE id = ?", recipeId);
        assertThat(((BigDecimal) restoredRecipe.get("rating_avg")).doubleValue()).isEqualTo(3.0);
        assertThat(restoredRecipe.get("review_count")).isEqualTo(2);
        assertThat(restoredRecipe.get("version")).isEqualTo(5);
    }

    @Test
    @DisplayName("Edge Case 8: Staff conflict-of-interest shield hides from Moderator and returns 403 STAFF_REPORT_RESTRICTED")
    void staffReportShieldEnforcedForModeratorAndPermittedForAdmin() throws Exception {
        long staffRecipeId = seedPublishedRecipe(moderatorB.userId(), "Món của Kiểm duyệt viên B", 0, null);
        String createdJson = mvc.perform(post("/api/v1/recipes/{id}/reports", staffRecipeId)
                        .header("Authorization", reporter1.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new CreateReportRequest(ReportReason.COPYRIGHT, "Báo cáo Staff"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long staffReportId = json.readTree(createdJson).get("reportId").asLong();

        // Hidden from Moderator A's queue
        mvc.perform(get(BASE_URL).header("Authorization", moderatorA.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(0));

        // Visible in Administrator's queue
        mvc.perform(get(BASE_URL).header("Authorization", admin.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1));

        // Direct detail or resolve by Moderator A -> 403 STAFF_REPORT_RESTRICTED
        mvc.perform(get(BASE_URL + "/" + staffReportId).header("Authorization", moderatorA.bearer()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("STAFF_REPORT_RESTRICTED"));

        mvc.perform(post(BASE_URL + "/" + staffReportId + "/resolve")
                        .header("Authorization", moderatorA.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                new ResolveReportRequest(ReportResolutionType.DISMISS, "Bỏ qua", null))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("STAFF_REPORT_RESTRICTED"));

        // Administrator resolves successfully
        mvc.perform(post(BASE_URL + "/" + staffReportId + "/resolve")
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                new ResolveReportRequest(ReportResolutionType.DISMISS, "Không vi phạm", null))))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("DELETE_CONTENT preserves user infraction action, SUSPEND_USER delegates to 010, and HIDE_CONTENT archives featured recipe")
    void deleteContentSuspendUserAndRecipeArchiveResolutions() throws Exception {
        long recipeId = seedPublishedRecipe(authorId, "Món đang ghim nổi bật", 1, 4);
        long reviewId = seedReview(recipeId, reviewerId, (short) 1, "Bình luận quảng cáo cờ bạc");

        long reviewReportId = json.readTree(mvc.perform(post("/api/v1/reviews/{id}/reports", reviewId)
                        .header("Authorization", reporter1.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new CreateReportRequest(ReportReason.SPAM, "Spam cờ bạc"))))
                .andReturn().getResponse().getContentAsString()).get("reportId").asLong();

        // DELETE_CONTENT removes review row AND preserves DELETE moderation_actions row on target_user_id
        mvc.perform(post(BASE_URL + "/" + reviewReportId + "/resolve")
                        .header("Authorization", moderatorA.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                new ResolveReportRequest(ReportResolutionType.DELETE_CONTENT, "Xóa bình luận cờ bạc", null))))
                .andExpect(status().isOk());

        assertThat(jdbc.queryForObject("SELECT count(*) FROM reviews WHERE id = ?", Long.class, reviewId)).isZero();
        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM moderation_actions WHERE target_user_id = ? AND action = 'DELETE'",
                Long.class, reviewerId)).isEqualTo(1L);

        // SUSPEND_USER on user report suspends user via AccountAdminFacade
        long userReportId = json.readTree(mvc.perform(post("/api/v1/users/{id}/reports", reviewerId)
                        .header("Authorization", reporter1.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new CreateReportRequest(ReportReason.SPAM, "Tái phạm spam"))))
                .andReturn().getResponse().getContentAsString()).get("reportId").asLong();

        mvc.perform(post(BASE_URL + "/" + userReportId + "/resolve")
                        .header("Authorization", moderatorA.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                new ResolveReportRequest(ReportResolutionType.SUSPEND_USER, "Đình chỉ 7 ngày", 7))))
                .andExpect(status().isOk());

        assertThat(jdbc.queryForObject("SELECT status FROM users WHERE id = ?", String.class, reviewerId))
                .isEqualTo("SUSPENDED");

        // HIDE_CONTENT on featured recipe archives it and clears featured_position
        long recipeReportId = json.readTree(mvc.perform(post("/api/v1/recipes/{id}/reports", recipeId)
                        .header("Authorization", reporter1.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new CreateReportRequest(ReportReason.UNSAFE, "Công thức nguy hiểm"))))
                .andReturn().getResponse().getContentAsString()).get("reportId").asLong();

        mvc.perform(post(BASE_URL + "/" + recipeReportId + "/resolve")
                        .header("Authorization", moderatorA.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                new ResolveReportRequest(ReportResolutionType.HIDE_CONTENT, "Gỡ bỏ khẩn cấp", null))))
                .andExpect(status().isOk());

        Map<String, Object> archived = jdbc.queryForMap(
                "SELECT status, featured_position FROM recipes WHERE id = ?", recipeId);
        assertThat(archived.get("status")).isEqualTo("ARCHIVED");
        assertThat(archived.get("featured_position")).isNull();
    }

    @Test
    @DisplayName("Concurrent resolution of same target reports yields one 200 and one 409 MODERATION_CONFLICT")
    void concurrentReportResolutionYieldsOne200AndOne409() throws Exception {
        long recipeId = seedPublishedRecipe(authorId, "Bánh xèo miền Tây giòn rụm", 0, null);
        long reviewId = seedReview(recipeId, reviewerId, (short) 2, "Bình luận đang bị 2 người báo cáo");

        SignedIn reporter2 = support.signedInMember();
        long reportA = json.readTree(mvc.perform(post("/api/v1/reviews/{id}/reports", reviewId)
                        .header("Authorization", reporter1.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new CreateReportRequest(ReportReason.SPAM, "Báo cáo 1"))))
                .andReturn().getResponse().getContentAsString()).get("reportId").asLong();
        long reportB = json.readTree(mvc.perform(post("/api/v1/reviews/{id}/reports", reviewId)
                        .header("Authorization", reporter2.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new CreateReportRequest(ReportReason.OFFENSIVE, "Báo cáo 2"))))
                .andReturn().getResponse().getContentAsString()).get("reportId").asLong();

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<MockHttpServletResponse> first = pool.submit(() -> {
                ready.countDown();
                start.await(10, TimeUnit.SECONDS);
                return mvc.perform(post(BASE_URL + "/" + reportA + "/resolve")
                                .header("Authorization", moderatorA.bearer())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json.writeValueAsString(
                                        new ResolveReportRequest(ReportResolutionType.HIDE_CONTENT, "Ẩn", null))))
                        .andReturn().getResponse();
            });
            Future<MockHttpServletResponse> second = pool.submit(() -> {
                ready.countDown();
                start.await(10, TimeUnit.SECONDS);
                return mvc.perform(post(BASE_URL + "/" + reportB + "/resolve")
                                .header("Authorization", moderatorB.bearer())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json.writeValueAsString(
                                        new ResolveReportRequest(ReportResolutionType.DISMISS, "Bỏ qua", null))))
                        .andReturn().getResponse();
            });

            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
            start.countDown();

            MockHttpServletResponse resA = first.get(30, TimeUnit.SECONDS);
            MockHttpServletResponse resB = second.get(30, TimeUnit.SECONDS);

            assertThat(List.of(resA.getStatus(), resB.getStatus())).containsExactlyInAnyOrder(200, 409);
            MockHttpServletResponse conflict = resA.getStatus() == 409 ? resA : resB;
            assertThat(json.readTree(conflict.getContentAsString()).get("code").asText())
                    .isEqualTo("MODERATION_CONFLICT");
        }
    }

    @Test
    @DisplayName("SCRUM-129 / F04: AD06 returns /api/v1/media/<key> for recipe cover that serves image/jpeg and preserves /api/v1/media/cooksnaps/ prefix")
    void reportedRecipeCoverUrlInAd06LoadsDirectlyAndPreservesCooksnapPrefix() throws Exception {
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
                   SET title = 'Bánh mì chảo Hà Nội',
                       description = 'Món ăn sáng đậm đà.',
                       cuisine_id = ?,
                       category_id = ?,
                       difficulty = 'EASY',
                       prep_time_minutes = 10,
                       cook_time_minutes = 15,
                       servings = 2,
                       status = 'PUBLISHED',
                       published_at = now()
                 WHERE id = ?
                """, cuisineId, categoryId, recipeId);

        long stepId = jdbc.queryForObject("""
                INSERT INTO recipe_steps (recipe_id, position, title, content, timer_seconds)
                VALUES (?, 1, 'Chiên trứng ốp la', 'Đun nóng chảo gang và cho trứng vào.', 90)
                RETURNING id
                """, Long.class, recipeId);

        jdbc.update("""
                INSERT INTO recipe_media (
                    recipe_id, step_id, role, position, storage_key, content_type, size_bytes, uploaded_by
                ) VALUES (?, ?, 'STEP', 0, ?, 'image/jpeg', ?, ?)
                """, recipeId, stepId, storageKey, ONE_BY_ONE_PNG.length, author.userId());

        long recipeReportId = json.readTree(mvc.perform(post("/api/v1/recipes/{id}/reports", recipeId)
                        .header("Authorization", reporter1.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new CreateReportRequest(ReportReason.SPAM, "Kiểm thử ảnh AD06"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString()).get("reportId").asLong();

        String detailJson = mvc.perform(get(BASE_URL + "/" + recipeReportId).header("Authorization", moderatorA.bearer()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String coverImageUrl = json.readTree(detailJson).get("targetContext").get("mediaUrl").asText();
        assertThat(coverImageUrl).isEqualTo(expectedMediaUrl);

        mvc.perform(get(coverImageUrl))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/jpeg"));

        // Ensure cooksnap reports keep '/api/v1/media/cooksnaps/' prefix unchanged (070 contract)
        long reviewId = seedReview(recipeId, reviewerId, (short) 5, "Ảnh cooksnap thử nghiệm");
        String cooksnapKey = "cs_" + UUID.randomUUID() + ".webp";
        long cooksnapId = jdbc.queryForObject("""
                INSERT INTO cooksnaps (recipe_id, review_id, user_id, storage_key, content_type, size_bytes, caption, status)
                VALUES (?, ?, ?, ?, 'image/webp', 1024, 'Cooksnap AD06', 'VISIBLE')
                RETURNING id
                """, Long.class, recipeId, reviewId, reviewerId, cooksnapKey);

        long cooksnapReportId = json.readTree(mvc.perform(post("/api/v1/cooksnaps/{id}/reports", cooksnapId)
                        .header("Authorization", reporter1.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new CreateReportRequest(ReportReason.OTHER, "Kiểm thử cooksnap AD06"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString()).get("reportId").asLong();

        mvc.perform(get(BASE_URL + "/" + cooksnapReportId).header("Authorization", moderatorA.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetContext.mediaUrl").value("/api/v1/media/cooksnaps/" + cooksnapKey));
    }

    @Test
    @DisplayName("Administrator resolving report targeting own recipe or own account returns 403 SELF_MODERATION_FORBIDDEN")
    void administratorCannotSelfResolveReportTargetingOwnRecipeOrAccount() throws Exception {
        long ownRecipeId = seedPublishedRecipe(admin.userId(), "Món của Quản trị viên", 0, null);

        long recipeReportId = json.readTree(mvc.perform(post("/api/v1/recipes/{id}/reports", ownRecipeId)
                        .header("Authorization", reporter1.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new CreateReportRequest(ReportReason.SPAM, "Báo cáo bài của Admin"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString()).get("reportId").asLong();

        long userReportId = json.readTree(mvc.perform(post("/api/v1/users/{id}/reports", admin.userId())
                        .header("Authorization", reporter1.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new CreateReportRequest(ReportReason.OTHER, "Báo cáo tài khoản Admin"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString()).get("reportId").asLong();

        mvc.perform(post(BASE_URL + "/" + recipeReportId + "/resolve")
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                new ResolveReportRequest(ReportResolutionType.DISMISS, "Tự bỏ qua bài của mình", null))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("SELF_MODERATION_FORBIDDEN"));

        mvc.perform(post(BASE_URL + "/" + userReportId + "/resolve")
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                new ResolveReportRequest(ReportResolutionType.DISMISS, "Tự bỏ qua báo cáo về mình", null))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("SELF_MODERATION_FORBIDDEN"));

        assertThat(jdbc.queryForObject("SELECT status FROM reports WHERE id = ?", String.class, recipeReportId))
                .isEqualTo("OPEN");
        assertThat(jdbc.queryForObject("SELECT status FROM reports WHERE id = ?", String.class, userReportId))
                .isEqualTo("OPEN");
    }

    @Test
    @DisplayName("Reports submitted by a Moderator (for review, cooksnap, or user) are visible and resolvable only by Administrator")
    void reportsSubmittedByModeratorAreRestrictedToAdministrator() throws Exception {
        long recipeId = seedPublishedRecipe(authorId, "Món để Moderator báo cáo", 0, null);
        long reviewId = seedReview(recipeId, reviewerId, (short) 2, "Bình luận thô tục cần Admin xử lý");
        String cooksnapKey = "cs_mod_" + UUID.randomUUID() + ".webp";
        long cooksnapId = jdbc.queryForObject("""
                INSERT INTO cooksnaps (recipe_id, review_id, user_id, storage_key, content_type, size_bytes, caption, status)
                VALUES (?, ?, ?, ?, 'image/webp', 1024, 'Cooksnap vi phạm', 'VISIBLE')
                RETURNING id
                """, Long.class, recipeId, reviewId, reviewerId, cooksnapKey);

        long reviewReportId = json.readTree(mvc.perform(post("/api/v1/reviews/{id}/reports", reviewId)
                        .header("Authorization", moderatorA.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new CreateReportRequest(ReportReason.OFFENSIVE, "Mod báo bình luận"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString()).get("reportId").asLong();

        // Even if a regular member also reports the same review, the grouped target must stay restricted to Administrator
        mvc.perform(post("/api/v1/reviews/{id}/reports", reviewId)
                        .header("Authorization", reporter1.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new CreateReportRequest(ReportReason.SPAM, "Member cũng báo cáo"))))
                .andExpect(status().isCreated());

        long cooksnapReportId = json.readTree(mvc.perform(post("/api/v1/cooksnaps/{id}/reports", cooksnapId)
                        .header("Authorization", moderatorA.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new CreateReportRequest(ReportReason.UNSAFE, "Mod báo cooksnap"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString()).get("reportId").asLong();

        long userReportId = json.readTree(mvc.perform(post("/api/v1/users/{id}/reports", reviewerId)
                        .header("Authorization", moderatorA.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new CreateReportRequest(ReportReason.OTHER, "Mod báo tài khoản"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString()).get("reportId").asLong();

        // Hidden from both Moderator A (reporter) and Moderator B in queue and dashboard count
        mvc.perform(get(BASE_URL).header("Authorization", moderatorA.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(0));
        mvc.perform(get(BASE_URL).header("Authorization", moderatorB.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(0));
        mvc.perform(get("/api/v1/admin/dashboard").header("Authorization", moderatorB.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openReports").value(0));

        // Direct detail & resolve blocked with 403 STAFF_REPORT_RESTRICTED for both Moderators
        for (long restrictedId : List.of(reviewReportId, cooksnapReportId, userReportId)) {
            mvc.perform(get(BASE_URL + "/" + restrictedId).header("Authorization", moderatorA.bearer()))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("STAFF_REPORT_RESTRICTED"));
            mvc.perform(get(BASE_URL + "/" + restrictedId).header("Authorization", moderatorB.bearer()))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("STAFF_REPORT_RESTRICTED"));
            mvc.perform(post(BASE_URL + "/" + restrictedId + "/resolve")
                            .header("Authorization", moderatorB.bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json.writeValueAsString(
                                    new ResolveReportRequest(ReportResolutionType.DISMISS, "Thử xử lý", null))))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("STAFF_REPORT_RESTRICTED"));
        }

        // Administrator sees all 3 in queue & dashboard and can resolve them
        mvc.perform(get(BASE_URL).header("Authorization", admin.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3));
        mvc.perform(get("/api/v1/admin/dashboard").header("Authorization", admin.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openReports").value(3));

        mvc.perform(post(BASE_URL + "/" + reviewReportId + "/resolve")
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                new ResolveReportRequest(ReportResolutionType.HIDE_CONTENT, "Admin ẩn bình luận", null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.batchResolvedCount").value(2));

        mvc.perform(post(BASE_URL + "/" + cooksnapReportId + "/resolve")
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                new ResolveReportRequest(ReportResolutionType.HIDE_CONTENT, "Admin ẩn ảnh", null))))
                .andExpect(status().isOk());

        mvc.perform(post(BASE_URL + "/" + userReportId + "/resolve")
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                new ResolveReportRequest(ReportResolutionType.WARN_USER, "Admin cảnh cáo", null))))
                .andExpect(status().isOk());
    }
}
