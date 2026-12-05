package com.wikicook.admin.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.admin.dto.TaxonomyStatusRequest;
import com.wikicook.admin.dto.UpsertCategoryOrCuisineRequest;
import com.wikicook.admin.dto.UpsertIngredientRequest;
import com.wikicook.admin.dto.UpsertTagRequest;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import com.wikicook.support.AuthTestSupport.SignedIn;
import java.util.List;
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
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class AdminTaxonomyControllerIT extends AbstractPostgresIT {

    private static final String BASE_URL = "/api/v1/admin/taxonomies";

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
    private long allergenAId;
    private long allergenBId;
    private long unitId;

    @BeforeEach
    void setUp() {
        support.resetThrottle();
        moderator = support.signedIn(Role.MODERATOR, AccountStatus.ACTIVE, true);
        admin = support.signedIn(Role.ADMINISTRATOR, AccountStatus.ACTIVE, true);
        contributorId = support.createUser(Role.CONTRIBUTOR, AccountStatus.ACTIVE, true);
        dietaryUserId = support.createUser(Role.MEMBER, AccountStatus.ACTIVE, true);

        String suffix = UUID.randomUUID().toString().substring(0, 8);
        List<Long> existingAisles = jdbc.queryForList("SELECT id FROM aisle_categories ORDER BY id LIMIT 1", Long.class);
        aisleCategoryId = existingAisles.isEmpty()
                ? jdbc.queryForObject(
                        "INSERT INTO aisle_categories (code, name_vi) VALUES ('DAIRY', 'Sữa & Trứng') RETURNING id",
                        Long.class)
                : existingAisles.getFirst();

        allergenAId = jdbc.queryForObject(
                "INSERT INTO allergens (code, name_vi) VALUES (?, ?) RETURNING id",
                Long.class, "ALA-" + suffix.toUpperCase(), "Chất dị ứng A " + suffix);
        allergenBId = jdbc.queryForObject(
                "INSERT INTO allergens (code, name_vi) VALUES (?, ?) RETURNING id",
                Long.class, "ALB-" + suffix.toUpperCase(), "Chất dị ứng B " + suffix);
        unitId = jdbc.queryForObject(
                "INSERT INTO units (code, name_vi, unit_type) VALUES (?, 'g', 'MASS') RETURNING id",
                Long.class, "g-" + suffix);
    }

    @Test
    @DisplayName("RBAC: Moderator accesses /lookups (200) for AD11 but is blocked (403) from all AD08 taxonomy CRUD routes")
    void enforcesModeratorLookupsAndAdministratorOnlyCrud() throws Exception {
        mvc.perform(get(BASE_URL + "/lookups")).andExpect(status().isUnauthorized());

        mvc.perform(get(BASE_URL + "/lookups").header("Authorization", moderator.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.allergens").isArray())
                .andExpect(jsonPath("$.aisleCategories").isArray());

        mvc.perform(get(BASE_URL + "/categories").header("Authorization", moderator.bearer()))
                .andExpect(status().isForbidden());

        mvc.perform(post(BASE_URL + "/categories")
                        .header("Authorization", moderator.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new UpsertCategoryOrCuisineRequest("Món chè", 1, true))))
                .andExpect(status().isForbidden());

        mvc.perform(patch(BASE_URL + "/categories/1/status")
                        .header("Authorization", moderator.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new TaxonomyStatusRequest(false))))
                .andExpect(status().isForbidden());

        mvc.perform(delete(BASE_URL + "/categories/1").header("Authorization", moderator.bearer()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Administrator creates/updates across all 4 tabs, enforces 409 duplicate guard and 422 TAXONOMY_IN_USE guard")
    void administratorCrudDuplicateAndHardDeleteGuards() throws Exception {
        String token = UUID.randomUUID().toString().substring(0, 6);

        // 1. Create Category (201) with Vietnamese diacritic slugification
        MvcResult catCreated = mvc.perform(post(BASE_URL + "/categories")
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                new UpsertCategoryOrCuisineRequest("Đồ Nướng Đặc Biệt " + token, 2, true))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.taxonomyKind").value("CATEGORY"))
                .andExpect(jsonPath("$.slug").value("do-nuong-dac-biet-" + token.toLowerCase()))
                .andReturn();
        long catId = json.readTree(catCreated.getResponse().getContentAsString()).get("id").asLong();

        // Duplicate Category name (case & accent insensitive) -> 409 DUPLICATE_TAXONOMY_NAME
        mvc.perform(post(BASE_URL + "/categories")
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                new UpsertCategoryOrCuisineRequest("do nuong dac biet " + token, 0, true))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_TAXONOMY_NAME"));

        // 2. Create Cuisine (201) & unused Cuisine for hard-delete (204)
        MvcResult cuiCreated = mvc.perform(post(BASE_URL + "/cuisines")
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                new UpsertCategoryOrCuisineRequest("Ẩm Thực Huế " + token, 1, true))))
                .andExpect(status().isCreated())
                .andReturn();
        long cuisineId = json.readTree(cuiCreated.getResponse().getContentAsString()).get("id").asLong();

        MvcResult unusedCuiRes = mvc.perform(post(BASE_URL + "/cuisines")
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                new UpsertCategoryOrCuisineRequest("Ẩm Thực Thử Nghiệm " + token, 9, true))))
                .andExpect(status().isCreated())
                .andReturn();
        long unusedCuisineId = json.readTree(unusedCuiRes.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(delete(BASE_URL + "/cuisines/" + unusedCuisineId)
                        .header("Authorization", admin.bearer()))
                .andExpect(status().isNoContent());

        // 3. Create Tag (201) & Master Ingredient (201)
        MvcResult tagCreated = mvc.perform(post(BASE_URL + "/tags")
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                new UpsertTagRequest("Nồi chiên không dầu " + token, "EQUIPMENT", 1, true))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subKind").value("EQUIPMENT"))
                .andReturn();
        long tagId = json.readTree(tagCreated.getResponse().getContentAsString()).get("id").asLong();

        MvcResult ingCreated = mvc.perform(post(BASE_URL + "/ingredients")
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new UpsertIngredientRequest(
                                "Phô mai tươi " + token,
                                "DAIRY",
                                aisleCategoryId,
                                List.of(allergenAId, allergenBId),
                                true))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.allergens.length()").value(2))
                .andReturn();
        long ingredientId = json.readTree(ingCreated.getResponse().getContentAsString()).get("id").asLong();

        // Attach a PUBLISHED recipe using category, cuisine, tag, and ingredient
        Long recipeId = jdbc.queryForObject("""
                INSERT INTO recipes (
                    author_id, title, cuisine_id, category_id, difficulty,
                    prep_time_minutes, cook_time_minutes, servings, status,
                    submitted_at, published_at
                ) VALUES (
                    ?, ?, ?, ?, 'EASY', 10, 25, 4, 'PUBLISHED', now(), now()
                ) RETURNING id
                """, Long.class, contributorId, "Gà nướng phô mai Huế " + token, cuisineId, catId);
        jdbc.update("INSERT INTO recipe_tags (recipe_id, tag_id) VALUES (?, ?)", recipeId, tagId);
        jdbc.update(
                "INSERT INTO recipe_ingredients (recipe_id, ingredient_id, unit_id, quantity, position) VALUES (?, ?, ?, 150, 1)",
                recipeId, ingredientId, unitId);

        // Edge Case 6: Hard delete of referenced category MUST return 422 TAXONOMY_IN_USE
        mvc.perform(delete(BASE_URL + "/categories/" + catId)
                        .header("Authorization", admin.bearer()))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("TAXONOMY_IN_USE"));

        // List endpoint reflects publishedRecipeCount = 1
        mvc.perform(get(BASE_URL + "/categories")
                        .param("query", token)
                        .header("Authorization", admin.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(catId))
                .andExpect(jsonPath("$.items[0].publishedRecipeCount").value(1));

        // 4. Dietary notice & FTS reindex when updating ingredient (removing allergenA + renaming) and soft-deactivating
        jdbc.update("INSERT INTO user_allergens (user_id, allergen_id) VALUES (?, ?)", dietaryUserId, allergenAId);
        jdbc.update(
                "INSERT INTO user_excluded_ingredients (user_id, ingredient_id) VALUES (?, ?)",
                dietaryUserId, ingredientId);

        mvc.perform(put(BASE_URL + "/ingredients/" + ingredientId)
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new UpsertIngredientRequest(
                                "Phô mai Mozzarella " + token,
                                "DAIRY",
                                aisleCategoryId,
                                List.of(allergenBId),
                                true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Phô mai Mozzarella " + token))
                .andExpect(jsonPath("$.allergens.length()").value(1));

        Boolean ftsIndexed = jdbc.queryForObject(
                "SELECT search_vector IS NOT NULL FROM recipes WHERE id = ?", Boolean.class, recipeId);
        assertThat(ftsIndexed).isTrue();

        Long allergenRemovedNotices = jdbc.queryForObject(
                "SELECT count(*) FROM dietary_notices WHERE user_id = ? AND kind = 'ALLERGEN_REMOVED'",
                Long.class, dietaryUserId);
        assertThat(allergenRemovedNotices).isGreaterThanOrEqualTo(1L);

        // Soft-deactivate ingredient -> 200 OK + INGREDIENT_REMOVED dietary notice + TAXONOMY_DEACTIVATED audit log
        JsonNode deactivated = json.readTree(mvc.perform(patch(BASE_URL + "/ingredients/" + ingredientId + "/status")
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new TaxonomyStatusRequest(false))))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString());
        assertThat(deactivated.get("active").asBoolean()).isFalse();

        Long ingRemovedNotices = jdbc.queryForObject(
                "SELECT count(*) FROM dietary_notices WHERE user_id = ? AND kind = 'INGREDIENT_REMOVED'",
                Long.class, dietaryUserId);
        assertThat(ingRemovedNotices).isGreaterThanOrEqualTo(1L);

        Long auditLogs = jdbc.queryForObject(
                "SELECT count(*) FROM audit_logs WHERE target_type = 'INGREDIENT' AND target_id = ? AND action IN ('TAXONOMY_CREATED', 'TAXONOMY_UPDATED', 'TAXONOMY_DEACTIVATED')",
                Long.class, ingredientId);
        assertThat(auditLogs).isEqualTo(3L);
    }
}
