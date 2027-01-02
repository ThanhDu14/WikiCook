package com.wikicook.admin.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import com.wikicook.support.AuthTestSupport.SignedIn;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class AdminDashboardAndAuditIT extends AbstractPostgresIT {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private AuthTestSupport support;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private ObjectMapper json;

    private SignedIn member;
    private SignedIn reporter;
    private SignedIn moderator;
    private SignedIn admin;
    private long cuisineId;
    private long categoryId;

    @BeforeEach
    void setUp() {
        support.resetThrottle();
        member = support.signedInMember();
        reporter = support.signedInMember();
        moderator = support.signedIn(Role.MODERATOR, AccountStatus.ACTIVE, true);
        admin = support.signedIn(Role.ADMINISTRATOR, AccountStatus.ACTIVE, true);

        String suffix = UUID.randomUUID().toString().substring(0, 8);
        cuisineId = jdbc.queryForObject(
                "INSERT INTO cuisines (name, slug) VALUES (?, ?) RETURNING id",
                Long.class, "Miền Trung " + suffix, "mt-" + suffix);
        categoryId = jdbc.queryForObject(
                "INSERT INTO categories (name, slug) VALUES (?, ?) RETURNING id",
                Long.class, "Món bún " + suffix, "mb-" + suffix);
    }

    @Test
    @DisplayName("GET /api/v1/admin/dashboard (@ModeratorOnly) returns 8 live KPIs and popularRecipes with viewCount")
    void dashboardEnforcesModeratorOnlyAndReturnsOperationalKpis() throws Exception {
        mvc.perform(get("/api/v1/admin/dashboard")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/admin/dashboard").header("Authorization", member.bearer()))
                .andExpect(status().isForbidden());

        String token = UUID.randomUUID().toString().substring(0, 6);
        long pubRecipeId = jdbc.queryForObject("""
                INSERT INTO recipes (
                    author_id, title, cuisine_id, category_id, difficulty,
                    prep_time_minutes, cook_time_minutes, servings, status,
                    review_count, rating_avg, view_count, submitted_at, published_at
                ) VALUES (
                    ?, ?, ?, ?, 'EASY', 15, 30, 4, 'PUBLISHED',
                    999, 4.95, 4321, now(), now()
                ) RETURNING id
                """, Long.class, member.userId(), "Mì Quảng Phú Chiêm " + token, cuisineId, categoryId);

        jdbc.update("""
                INSERT INTO recipes (
                    author_id, title, cuisine_id, category_id, difficulty,
                    prep_time_minutes, cook_time_minutes, servings, status, submitted_at
                ) VALUES (?, ?, ?, ?, 'MEDIUM', 10, 20, 2, 'PENDING', now() - interval '2 hours')
                """, member.userId(), "Cao lầu Hội An " + token, cuisineId, categoryId);

        jdbc.update("""
                INSERT INTO reviews (recipe_id, user_id, rating, comment, status)
                VALUES (?, ?, 5, 'Nước dùng đậm đà chuẩn vị Quảng Nam!', 'VISIBLE')
                """, pubRecipeId, reporter.userId());

        jdbc.update("""
                INSERT INTO reports (reporter_id, recipe_id, reason, status)
                VALUES (?, ?, 'SPAM', 'OPEN')
                """, reporter.userId(), pubRecipeId);

        jdbc.update("""
                INSERT INTO ingredients (name, name_normalized, kind, status, proposed_by)
                VALUES (?, f_unaccent(lower(trim(?))), 'PLANT', 'PROPOSED', ?)
                """, "Rau đắng đất " + token, "Rau đắng đất " + token, member.userId());

        long startMs = System.currentTimeMillis();
        MvcResult result = mvc.perform(get("/api/v1/admin/dashboard").header("Authorization", moderator.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publishedRecipes").isNumber())
                .andExpect(jsonPath("$.pendingRecipes").isNumber())
                .andExpect(jsonPath("$.oldestPendingSubmittedAt").isNotEmpty())
                .andExpect(jsonPath("$.totalUsers").isNumber())
                .andExpect(jsonPath("$.openReports").isNumber())
                .andExpect(jsonPath("$.activeUsers7d").isNumber())
                .andExpect(jsonPath("$.totalReviewsAndCooksnaps").isNumber())
                .andExpect(jsonPath("$.platformAverageRating").isNumber())
                .andExpect(jsonPath("$.proposedIngredients").isNumber())
                .andExpect(jsonPath("$.popularRecipes[0].recipeId").value(pubRecipeId))
                .andExpect(jsonPath("$.popularRecipes[0].viewCount").value(4321))
                .andReturn();
        long elapsedMs = System.currentTimeMillis() - startMs;

        // NFR-002: Dashboard KPI response < 1000ms
        assertThat(elapsedMs).isLessThan(1000L);

        JsonNode body = json.readTree(result.getResponse().getContentAsString());
        assertThat(body.get("publishedRecipes").asLong()).isGreaterThanOrEqualTo(1L);
        assertThat(body.get("pendingRecipes").asLong()).isGreaterThanOrEqualTo(1L);
        assertThat(body.get("openReports").asLong()).isGreaterThanOrEqualTo(1L);
        assertThat(body.get("proposedIngredients").asLong()).isGreaterThanOrEqualTo(1L);
        assertThat(body.get("activeUsers7d").asLong()).isGreaterThanOrEqualTo(1L);
    }

    @Test
    @DisplayName("SCRUM-138: dashboard openReports matches the report queue each role can open (Moderator excludes Staff reports)")
    void openReportsBadgeMatchesRoleScopedReportQueue() throws Exception {
        String token = UUID.randomUUID().toString().substring(0, 6);
        long memberRecipeId = seedPublishedRecipe(member.userId(), "Bánh xèo " + token);
        long staffRecipeId = seedPublishedRecipe(moderator.userId(), "Bánh khọt của Moderator " + token);

        jdbc.update("INSERT INTO reports (reporter_id, recipe_id, reason, status) VALUES (?, ?, 'SPAM', 'OPEN')",
                reporter.userId(), memberRecipeId);
        jdbc.update("INSERT INTO reports (reporter_id, recipe_id, reason, status) VALUES (?, ?, 'COPYRIGHT', 'OPEN')",
                member.userId(), staffRecipeId);

        long moderatorBadge = dashboardOpenReports(moderator);
        long moderatorQueue = reportQueueTotal(moderator);
        long adminBadge = dashboardOpenReports(admin);
        long adminQueue = reportQueueTotal(admin);

        assertThat(moderatorBadge).isEqualTo(moderatorQueue);
        assertThat(adminBadge).isEqualTo(adminQueue);
        assertThat(adminBadge - moderatorBadge).isGreaterThanOrEqualTo(1L);
    }

    private long seedPublishedRecipe(long authorId, String title) {
        return jdbc.queryForObject("""
                INSERT INTO recipes (
                    author_id, title, cuisine_id, category_id, difficulty,
                    prep_time_minutes, cook_time_minutes, servings, status, submitted_at, published_at
                ) VALUES (?, ?, ?, ?, 'EASY', 10, 20, 2, 'PUBLISHED', now(), now())
                RETURNING id
                """, Long.class, authorId, title, cuisineId, categoryId);
    }

    private long dashboardOpenReports(SignedIn caller) throws Exception {
        String body = mvc.perform(get("/api/v1/admin/dashboard").header("Authorization", caller.bearer()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("openReports").asLong();
    }

    private long reportQueueTotal(SignedIn caller) throws Exception {
        String body = mvc.perform(get("/api/v1/admin/reports").param("size", "1").header("Authorization", caller.bearer()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("totalElements").asLong();
    }

    @Test
    @DisplayName("GET /api/v1/admin/audit-logs (@AdministratorOnly) filters by actorId & targetType in < 1000ms with 0% PII, paired with /admin/users/actors")
    void auditLogFiltersEnforceZeroPiiAndDecoupledActorLookupHandlesDeletedUsers() throws Exception {
        // Moderator is strictly forbidden (403) on both /admin/audit-logs and /admin/users/actors
        mvc.perform(get("/api/v1/admin/audit-logs").header("Authorization", moderator.bearer()))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/admin/users/actors")
                        .param("ids", String.valueOf(admin.userId()))
                        .header("Authorization", moderator.bearer()))
                .andExpect(status().isForbidden());

        // Create a temporary actor, write an audit log entry, then hard-delete that user row to simulate a deleted account
        long deletedActorId = support.createUser(Role.MODERATOR, AccountStatus.ACTIVE, true);
        long targetRecipeId = 7_700_000L + (System.nanoTime() % 100_000L);
        Instant occurredAt = Instant.now();

        jdbc.update("""
                INSERT INTO audit_logs (actor_id, action, target_type, target_id, details, created_at)
                VALUES (?, 'RECIPE_APPROVED', 'RECIPE', ?, '{"beforeStatus":"PENDING","afterStatus":"PUBLISHED"}'::jsonb, ?)
                """, admin.userId(), targetRecipeId, Timestamp.from(occurredAt));

        jdbc.update("""
                INSERT INTO audit_logs (actor_id, action, target_type, target_id, details, created_at)
                VALUES (?, 'REPORT_RESOLVED', 'REVIEW', ?, '{"resolution":"HIDE_CONTENT","resolvedReportCount":2}'::jsonb, ?)
                """, deletedActorId, targetRecipeId, Timestamp.from(occurredAt.plusSeconds(1)));

        jdbc.update("DELETE FROM users WHERE id = ?", deletedActorId);

        long startMs = System.currentTimeMillis();
        MvcResult auditRes = mvc.perform(get("/api/v1/admin/audit-logs")
                        .param("actorId", String.valueOf(admin.userId()))
                        .param("targetType", "RECIPE")
                        .param("targetId", String.valueOf(targetRecipeId))
                        .header("Authorization", admin.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].action").value("RECIPE_APPROVED"))
                .andExpect(jsonPath("$.content[0].actorId").value(admin.userId()))
                .andExpect(jsonPath("$.content[0].targetType").value("RECIPE"))
                .andReturn();
        long elapsedMs = System.currentTimeMillis() - startMs;

        // NFR-002: Audit filter query < 1000ms
        assertThat(elapsedMs).isLessThan(1000L);

        // NFR-009: AuditLogDto payload MUST NOT contain displayName or email
        String rawPayload = auditRes.getResponse().getContentAsString();
        assertThat(rawPayload).doesNotContain("displayName").doesNotContain("email");

        // Deleted actor entry remains intact in audit_logs and filterable by actorId
        mvc.perform(get("/api/v1/admin/audit-logs")
                        .param("actorId", String.valueOf(deletedActorId))
                        .param("targetType", "REVIEW")
                        .header("Authorization", admin.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].actorId").value(deletedActorId));

        // Decoupled actor display-name lookup returns existing admin's name and omits deletedActorId cleanly
        MvcResult actorsRes = mvc.perform(get("/api/v1/admin/users/actors")
                        .param("ids", admin.userId() + "," + deletedActorId)
                        .header("Authorization", admin.bearer()))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode actorMap = json.readTree(actorsRes.getResponse().getContentAsString());
        assertThat(actorMap.has(String.valueOf(admin.userId()))).isTrue();
        assertThat(actorMap.has(String.valueOf(deletedActorId))).isFalse();
    }
}
