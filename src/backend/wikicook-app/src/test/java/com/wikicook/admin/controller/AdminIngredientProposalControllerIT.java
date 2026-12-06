package com.wikicook.admin.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.admin.dto.ApproveIngredientProposalRequest;
import com.wikicook.admin.dto.MergeIngredientProposalRequest;
import com.wikicook.admin.dto.RejectIngredientProposalRequest;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import com.wikicook.support.AuthTestSupport.SignedIn;
import java.util.List;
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
class AdminIngredientProposalControllerIT extends AbstractPostgresIT {

    private static final String BASE_URL = "/api/v1/admin/ingredient-proposals";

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
    private long contributorId;
    private long dietaryUserId;
    private long aisleCategoryId;
    private long allergenId;
    private long cuisineId;
    private long categoryId;
    private long unitId;

    @BeforeEach
    void setUp() {
        support.resetThrottle();
        jdbc.update("DELETE FROM recipe_ingredients WHERE ingredient_id IN (SELECT id FROM ingredients WHERE status = 'PROPOSED')");
        jdbc.update("DELETE FROM shopping_list_items WHERE ingredient_id IN (SELECT id FROM ingredients WHERE status = 'PROPOSED')");
        jdbc.update("DELETE FROM user_aisle_preferences WHERE ingredient_id IN (SELECT id FROM ingredients WHERE status = 'PROPOSED')");
        jdbc.update("DELETE FROM user_excluded_ingredients WHERE ingredient_id IN (SELECT id FROM ingredients WHERE status = 'PROPOSED')");
        jdbc.update("DELETE FROM ingredients WHERE status = 'PROPOSED'");

        moderator = support.signedIn(Role.MODERATOR, AccountStatus.ACTIVE, true);
        admin = support.signedIn(Role.ADMINISTRATOR, AccountStatus.ACTIVE, true);
        contributorId = support.createUser(Role.CONTRIBUTOR, AccountStatus.ACTIVE, true);
        dietaryUserId = support.createUser(Role.MEMBER, AccountStatus.ACTIVE, true);

        String suffix = UUID.randomUUID().toString().substring(0, 8);
        List<Long> existingAisles = jdbc.queryForList("SELECT id FROM aisle_categories ORDER BY id LIMIT 1", Long.class);
        aisleCategoryId = existingAisles.isEmpty()
                ? jdbc.queryForObject(
                        "INSERT INTO aisle_categories (code, name_vi) VALUES ('PRODUCE', 'Rau củ quả') RETURNING id",
                        Long.class)
                : existingAisles.getFirst();

        allergenId = jdbc.queryForObject(
                "INSERT INTO allergens (code, name_vi) VALUES (?, ?) RETURNING id",
                Long.class, "AL-" + suffix.toUpperCase(), "Dị ứng thử " + suffix);
        cuisineId = jdbc.queryForObject(
                "INSERT INTO cuisines (name, slug) VALUES (?, ?) RETURNING id",
                Long.class, "Miền Nam " + suffix, "mn-" + suffix);
        categoryId = jdbc.queryForObject(
                "INSERT INTO categories (name, slug) VALUES (?, ?) RETURNING id",
                Long.class, "Canh chua " + suffix, "cc-" + suffix);
        unitId = jdbc.queryForObject(
                "INSERT INTO units (code, name_vi, unit_type) VALUES (?, 'bó', 'COUNT') RETURNING id",
                Long.class, "bo-" + suffix);
    }

    private long insertIngredient(String name, String status, Long proposedBy) {
        return jdbc.queryForObject("""
                INSERT INTO ingredients (name, name_normalized, kind, status, proposed_by)
                VALUES (?, f_unaccent(lower(trim(?))), 'PLANT', ?, ?)
                RETURNING id
                """, Long.class, name, name, status, proposedBy);
    }

    private long insertRecipeWithIngredient(long authorId, String title, String status, long ingredientId) {
        Long recipeId = jdbc.queryForObject("""
                INSERT INTO recipes (
                    author_id, title, cuisine_id, category_id, difficulty,
                    prep_time_minutes, cook_time_minutes, servings, status,
                    submitted_at, published_at
                ) VALUES (
                    ?, ?, ?, ?, 'EASY', 10, 20, 4, ?,
                    now(), CASE WHEN ? = 'PUBLISHED' THEN now() ELSE NULL END
                ) RETURNING id
                """, Long.class, authorId, title, cuisineId, categoryId, status, status);
        jdbc.update("""
                INSERT INTO recipe_ingredients (recipe_id, ingredient_id, unit_id, quantity, position)
                VALUES (?, ?, ?, 1, 1)
                """, recipeId, ingredientId, unitId);
        return recipeId;
    }

    @Test
    @DisplayName("@ModeratorOnly: blocks Member/Contributor (403) and allows Moderator/Admin with pg_trgm nearestMatch")
    void enforcesModeratorOnlyAndReturnsPgTrgmNearestMatch() throws Exception {
        mvc.perform(get(BASE_URL)).andExpect(status().isUnauthorized());

        SignedIn member = support.signedInMember();
        mvc.perform(get(BASE_URL).header("Authorization", member.bearer())).andExpect(status().isForbidden());

        String token = UUID.randomUUID().toString().substring(0, 6);
        long approvedId = insertIngredient("Rau ngò om đặc sản " + token, "APPROVED", null);
        long proposalId = insertIngredient("rau ngo om dac san " + token + " tươi", "PROPOSED", contributorId);
        long recipeId = insertRecipeWithIngredient(contributorId, "Canh chua cá lóc miền Tây", "PENDING", proposalId);

        mvc.perform(get(BASE_URL).header("Authorization", moderator.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(proposalId))
                .andExpect(jsonPath("$.items[0].nearestMatch.id").value(approvedId))
                .andExpect(jsonPath("$.items[0].recipes[0].id").value(recipeId));

        mvc.perform(get(BASE_URL).header("Authorization", admin.bearer())).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Approve proposal updates status, aisle, allergens, FTS vector and writes audit log")
    void approveProposalPersistsMetadataAndAuditLog() throws Exception {
        String token = UUID.randomUUID().toString().substring(0, 6);
        long proposalId = insertIngredient("Lá giang rừng " + token, "PROPOSED", contributorId);
        long publishedRecipeId = insertRecipeWithIngredient(
                contributorId, "Lẩu gà lá giang chuẩn vị", "PUBLISHED", proposalId);

        ApproveIngredientProposalRequest req = new ApproveIngredientProposalRequest(
                "Lá giang rừng sạch " + token, "PLANT", aisleCategoryId, List.of(allergenId));

        mvc.perform(post(BASE_URL + "/" + proposalId + "/approve")
                        .header("Authorization", moderator.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(proposalId))
                .andExpect(jsonPath("$.subKind").value("PLANT"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.allergens[0].id").value(allergenId));

        Boolean reindexed = jdbc.queryForObject(
                "SELECT search_vector IS NOT NULL FROM recipes WHERE id = ?", Boolean.class, publishedRecipeId);
        assertThat(reindexed).isTrue();

        Long auditCount = jdbc.queryForObject(
                "SELECT count(*) FROM audit_logs WHERE action = 'INGREDIENT_PROPOSAL_APPROVED' AND target_id = ?",
                Long.class, proposalId);
        assertThat(auditCount).isEqualTo(1L);
    }

    @Test
    @DisplayName("Merge proposal repoints references without PK collision, writes INGREDIENT_MERGED dietary_notices and deletes proposal")
    void mergeProposalRepointsReferencesAndWritesDietaryNotices() throws Exception {
        String token = UUID.randomUUID().toString().substring(0, 6);
        long targetId = insertIngredient("Bạc hà (dọc mùng) " + token, "APPROVED", null);
        long proposalId = insertIngredient("dọc mùng " + token, "PROPOSED", contributorId);
        long recipeId = insertRecipeWithIngredient(contributorId, "Canh chua cá bông lau", "PUBLISHED", proposalId);

        // User excludes BOTH proposal and target to verify ON CONFLICT DO NOTHING safety
        jdbc.update("INSERT INTO user_excluded_ingredients (user_id, ingredient_id) VALUES (?, ?)",
                dietaryUserId, proposalId);
        jdbc.update("INSERT INTO user_excluded_ingredients (user_id, ingredient_id) VALUES (?, ?)",
                dietaryUserId, targetId);
        jdbc.update("INSERT INTO user_aisle_preferences (user_id, ingredient_id, aisle_category_id) VALUES (?, ?, ?)",
                dietaryUserId, proposalId, aisleCategoryId);

        mvc.perform(post(BASE_URL + "/" + proposalId + "/merge")
                        .header("Authorization", moderator.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new MergeIngredientProposalRequest(targetId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(targetId));

        assertThat(jdbc.queryForObject("SELECT count(*) FROM ingredients WHERE id = ?", Long.class, proposalId))
                .isZero();
        assertThat(jdbc.queryForObject(
                "SELECT ingredient_id FROM recipe_ingredients WHERE recipe_id = ?", Long.class, recipeId))
                .isEqualTo(targetId);

        Map<String, Object> notice = jdbc.queryForMap("""
                SELECT kind, subject_name, replacement_name
                  FROM dietary_notices
                 WHERE user_id = ? AND kind = 'INGREDIENT_MERGED'
                 ORDER BY id DESC LIMIT 1
                """, dietaryUserId);
        assertThat(notice.get("subject_name")).isEqualTo("dọc mùng " + token);
        assertThat(notice.get("replacement_name")).isEqualTo("Bạc hà (dọc mùng) " + token);

        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM audit_logs WHERE action = 'INGREDIENT_PROPOSAL_MERGED' AND target_id = ?",
                Long.class, targetId)).isGreaterThanOrEqualTo(1L);
    }

    @Test
    @DisplayName("Reject proposal sets REJECTED, transitions referencing PENDING recipe to REVISION_REQUESTED and writes dietary_notices")
    void rejectProposalTransitionsPendingRecipeAndWritesNotice() throws Exception {
        String token = UUID.randomUUID().toString().substring(0, 6);
        long proposalId = insertIngredient("Gia vị bí truyền " + token, "PROPOSED", contributorId);
        long pendingRecipeId = insertRecipeWithIngredient(
                contributorId, "Món xào gia vị lạ", "PENDING", proposalId);
        jdbc.update("INSERT INTO user_excluded_ingredients (user_id, ingredient_id) VALUES (?, ?)",
                dietaryUserId, proposalId);

        mvc.perform(post(BASE_URL + "/" + proposalId + "/reject")
                        .header("Authorization", moderator.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                new RejectIngredientProposalRequest("Tên nguyên liệu mơ hồ, không định danh được"))))
                .andExpect(status().isNoContent());

        assertThat(jdbc.queryForObject(
                "SELECT status || ':' || is_active FROM ingredients WHERE id = ?", String.class, proposalId))
                .isEqualTo("REJECTED:false");
        assertThat(jdbc.queryForObject("SELECT status FROM recipes WHERE id = ?", String.class, pendingRecipeId))
                .isEqualTo("REVISION_REQUESTED");
        assertThat(jdbc.queryForObject(
                "SELECT message FROM recipe_status_history WHERE recipe_id = ? AND to_status = 'REVISION_REQUESTED'",
                String.class, pendingRecipeId))
                .contains("Tên nguyên liệu mơ hồ");
        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM dietary_notices WHERE user_id = ? AND kind = 'INGREDIENT_REMOVED'",
                Long.class, dietaryUserId)).isGreaterThanOrEqualTo(1L);
    }
}
