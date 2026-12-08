package com.wikicook.admin.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import com.wikicook.support.AuthTestSupport.SignedIn;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class AdminUserGovernanceIT extends AbstractPostgresIT {

    private static final String BASE_URL = "/api/v1/admin/users";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private AuthTestSupport support;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private ObjectMapper json;

    private SignedIn moderator;
    private SignedIn admin;
    private long cuisineId;
    private long categoryId;

    @BeforeEach
    void setUp() {
        support.resetThrottle();
        moderator = support.signedIn(Role.MODERATOR, AccountStatus.ACTIVE, true);
        admin = support.signedIn(Role.ADMINISTRATOR, AccountStatus.ACTIVE, true);

        String suffix = UUID.randomUUID().toString().substring(0, 8);
        cuisineId = jdbc.queryForObject(
                "INSERT INTO cuisines (name, slug) VALUES (?, ?) RETURNING id",
                Long.class, "Bắc Bộ " + suffix, "bb-" + suffix);
        categoryId = jdbc.queryForObject(
                "INSERT INTO categories (name, slug) VALUES (?, ?) RETURNING id",
                Long.class, "Món kho " + suffix, "mk-" + suffix);
    }

    private long seedRecipe(long authorId, String title, String status, Integer featuredPos) {
        if (featuredPos != null) {
            jdbc.update("UPDATE recipes SET featured_position = NULL WHERE featured_position = ?", featuredPos);
        }
        return jdbc.queryForObject("""
                INSERT INTO recipes (
                    author_id, title, description, cuisine_id, category_id, difficulty,
                    prep_time_minutes, cook_time_minutes, servings, status,
                    submitted_at, published_at, featured_position
                ) VALUES (
                    ?, ?, 'Mô tả chi tiết món kho đậm đà.', ?, ?, 'MEDIUM',
                    15, 45, 4, ?,
                    now(), CASE WHEN ? = 'PUBLISHED' THEN now() ELSE NULL END, ?
                ) RETURNING id
                """, Long.class, authorId, title, cuisineId, categoryId, status, status, featuredPos);
    }

    @Test
    @DisplayName("Search masks emails (n***@...), excludes is_system accounts, and returns combined infraction dossier")
    void searchMasksEmailsExcludesSystemAndBuildsDossier() throws Exception {
        mvc.perform(get(BASE_URL)).andExpect(status().isUnauthorized());
        SignedIn member = support.signedInMember();
        mvc.perform(get(BASE_URL).header("Authorization", member.bearer())).andExpect(status().isForbidden());

        String uniquePrefix = "nguyenvanan" + (System.nanoTime() % 1_000_000L);
        String rawEmail = uniquePrefix + "@gmail.com";
        long targetUser = jdbc.queryForObject("""
                INSERT INTO users (email, display_name, role, status, email_verified_at)
                VALUES (?, 'Nguyễn Văn An Đặc Biệt', 'CONTRIBUTOR', 'ACTIVE', now())
                RETURNING id
                """, Long.class, rawEmail);
        long systemUser = support.systemAccount();

        seedRecipe(targetUser, "Cá kho làng Vũ Đại", "PUBLISHED", null);
        jdbc.update("""
                INSERT INTO moderation_actions (actor_id, target_user_id, action, reason)
                VALUES (?, ?, 'WARN', 'Nhắc nhở ghi nguồn công thức')
                """, moderator.userId(), targetUser);

        String listBody = mvc.perform(get(BASE_URL)
                        .param("query", uniquePrefix)
                        .param("role", "CONTRIBUTOR")
                        .header("Authorization", moderator.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].id").value(targetUser))
                .andExpect(jsonPath("$.items[0].maskedEmail").value("n***@gmail.com"))
                .andExpect(jsonPath("$.items[0].publishedRecipeCount").value(1))
                .andReturn().getResponse().getContentAsString();

        assertThat(listBody).doesNotContain(rawEmail);

        String dossierBody = mvc.perform(get(BASE_URL + "/" + targetUser + "/dossier")
                        .header("Authorization", moderator.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maskedEmail").value("n***@gmail.com"))
                .andExpect(jsonPath("$.warningCount").value(1))
                .andExpect(jsonPath("$.history[0].entryType").value("MODERATION_ACTION"))
                .andExpect(jsonPath("$.history[0].kindOrAction").value("WARN"))
                .andReturn().getResponse().getContentAsString();

        assertThat(dossierBody).doesNotContain(rawEmail);

        // System account is hidden (404)
        mvc.perform(get(BASE_URL + "/" + systemUser + "/dossier")
                        .header("Authorization", admin.bearer()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("FR-011 / Edge Case 4: Moderator suspends <= 30 days (preserving content) and receives 403 on ban/role/reinstatement")
    void moderatorSuspensionPreservesContentAndBlocksAdminOnlyActions() throws Exception {
        long targetUser = support.createUser(Role.CONTRIBUTOR, AccountStatus.ACTIVE, true);
        long pubRecipeId = seedRecipe(targetUser, "Thịt kho tàu trứng vịt", "PUBLISHED", null);

        Instant ends14d = Instant.now().plus(Duration.ofDays(14)).truncatedTo(ChronoUnit.SECONDS);
        mvc.perform(post(BASE_URL + "/" + targetUser + "/suspension")
                        .header("Authorization", moderator.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("reason", "Spam bình luận", "endsAt", ends14d.toString()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUSPENDED"));

        // Edge Case 4: Existing PUBLISHED recipe remains PUBLISHED during temporary suspension
        assertThat(jdbc.queryForObject("SELECT status FROM recipes WHERE id = ?", String.class, pubRecipeId))
                .isEqualTo("PUBLISHED");

        // Moderator blocked on > 30 days, ban, role change, reinstatement
        long otherTarget = support.createUser(Role.MEMBER, AccountStatus.ACTIVE, true);
        Instant ends31d = Instant.now().plus(Duration.ofDays(31)).truncatedTo(ChronoUnit.SECONDS);
        mvc.perform(post(BASE_URL + "/" + otherTarget + "/suspension")
                        .header("Authorization", moderator.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("reason", "Quá hạn", "endsAt", ends31d.toString()))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("SUSPENSION_LIMIT_EXCEEDED"));

        mvc.perform(post(BASE_URL + "/" + otherTarget + "/ban")
                        .header("Authorization", moderator.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("reason", "Cấm"))))
                .andExpect(status().isForbidden());

        mvc.perform(patch(BASE_URL + "/" + otherTarget + "/role")
                        .header("Authorization", moderator.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("role", "CONTRIBUTOR"))))
                .andExpect(status().isForbidden());

        mvc.perform(post(BASE_URL + "/" + targetUser + "/reinstatement")
                        .header("Authorization", moderator.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("reason", "Mở khóa"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Edge Case 5: Permanent ban cascades synchronously to archive PUBLISHED recipes and reject PENDING recipes/revisions")
    void permanentBanCascadesToArchivePublishedAndRejectPending() throws Exception {
        long bannedAuthor = support.createUser(Role.CONTRIBUTOR, AccountStatus.ACTIVE, true);
        long publishedFeaturedId = seedRecipe(bannedAuthor, "Phở bò tái lăn gia truyền", "PUBLISHED", 6);
        long publishedWithPendingRevId = seedRecipe(bannedAuthor, "Bún riêu cua đồng", "PUBLISHED", null);
        long pendingRecipeId = seedRecipe(bannedAuthor, "Bún măng vịt chờ duyệt", "PENDING", null);
        long pendingRevId = jdbc.queryForObject("""
                INSERT INTO recipe_revisions (recipe_id, status, content, version, submitted_at)
                VALUES (?, 'PENDING', '{"title":"Bún riêu cua ốc"}'::jsonb, 0, now())
                RETURNING id
                """, Long.class, publishedWithPendingRevId);

        mvc.perform(post(BASE_URL + "/" + bannedAuthor + "/ban")
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("reason", "Tài khoản phát tán mã độc"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("BANNED"));

        Map<String, Object> archivedRow = jdbc.queryForMap(
                "SELECT status, archived_at, featured_position FROM recipes WHERE id = ?", publishedFeaturedId);
        assertThat(archivedRow.get("status")).isEqualTo("ARCHIVED");
        assertThat(archivedRow.get("archived_at")).isNotNull();
        assertThat(archivedRow.get("featured_position")).isNull();

        assertThat(jdbc.queryForObject("SELECT status FROM recipes WHERE id = ?", String.class, pendingRecipeId))
                .isEqualTo("REJECTED");
        assertThat(jdbc.queryForObject("SELECT status FROM recipe_revisions WHERE id = ?", String.class, pendingRevId))
                .isEqualTo("REJECTED");
    }

    @Test
    @DisplayName("GET /api/v1/admin/users/actors is @AdministratorOnly and omits deleted GDPR accounts")
    void lookupActorsEnforcesAdminOnlyAndOmitsDeletedAccounts() throws Exception {
        long liveActor = support.createUser(Role.MODERATOR, AccountStatus.ACTIVE, true);
        long deletedActor = support.createUser(Role.MODERATOR, AccountStatus.ACTIVE, true);
        jdbc.update("DELETE FROM users WHERE id = ?", deletedActor);

        mvc.perform(get(BASE_URL + "/actors")
                        .param("ids", liveActor + "," + deletedActor)
                        .header("Authorization", moderator.bearer()))
                .andExpect(status().isForbidden());

        String body = mvc.perform(get(BASE_URL + "/actors")
                        .param("ids", liveActor + "," + deletedActor)
                        .header("Authorization", admin.bearer()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode map = json.readTree(body);
        assertThat(map.has(String.valueOf(liveActor))).isTrue();
        assertThat(map.has(String.valueOf(deletedActor))).isFalse();
    }
}
