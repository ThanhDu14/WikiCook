package com.wikicook.admin.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.admin.dto.PinFeaturedRecipeRequest;
import com.wikicook.admin.dto.ReorderFeaturedRecipesRequest;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import com.wikicook.support.AuthTestSupport.SignedIn;
import java.util.ArrayList;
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

@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class AdminFeaturedRecipeControllerIT extends AbstractPostgresIT {

    private static final String BASE_URL = "/api/v1/admin/featured-recipes";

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
    private long authorId;
    private long cuisineId;
    private long categoryId;

    @BeforeEach
    void setUp() {
        support.resetThrottle();
        jdbc.update("UPDATE recipes SET featured_position = NULL WHERE featured_position IS NOT NULL");

        moderator = support.signedIn(Role.MODERATOR, AccountStatus.ACTIVE, true);
        admin = support.signedIn(Role.ADMINISTRATOR, AccountStatus.ACTIVE, true);
        authorId = support.createUser(Role.CONTRIBUTOR, AccountStatus.ACTIVE, true);

        String suffix = UUID.randomUUID().toString().substring(0, 8);
        cuisineId = jdbc.queryForObject(
                "INSERT INTO cuisines (name, slug) VALUES (?, ?) RETURNING id",
                Long.class, "Bắc Bộ " + suffix, "bb-" + suffix);
        categoryId = jdbc.queryForObject(
                "INSERT INTO categories (name, slug) VALUES (?, ?) RETURNING id",
                Long.class, "Món chính " + suffix, "mc-" + suffix);
    }

    private long insertRecipe(String title, String status, int version) {
        return jdbc.queryForObject("""
                INSERT INTO recipes (
                    author_id, title, cuisine_id, category_id, difficulty,
                    prep_time_minutes, cook_time_minutes, servings, status,
                    version, submitted_at, published_at
                ) VALUES (
                    ?, ?, ?, ?, 'EASY', 15, 30, 4, ?,
                    ?, now(), CASE WHEN ? = 'PUBLISHED' THEN now() ELSE NULL END
                ) RETURNING id
                """, Long.class, authorId, title, cuisineId, categoryId, status, version, status);
    }

    @Test
    @DisplayName("@AdministratorOnly: blocks Moderator (403) across all /api/v1/admin/featured-recipes routes")
    void blocksModeratorOnAllFeaturedCurationRoutes() throws Exception {
        mvc.perform(get(BASE_URL)).andExpect(status().isUnauthorized());

        mvc.perform(get(BASE_URL).header("Authorization", moderator.bearer()))
                .andExpect(status().isForbidden());
        mvc.perform(get(BASE_URL + "/candidates").header("Authorization", moderator.bearer()))
                .andExpect(status().isForbidden());
        mvc.perform(post(BASE_URL)
                        .header("Authorization", moderator.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new PinFeaturedRecipeRequest(1L, 1))))
                .andExpect(status().isForbidden());
        mvc.perform(put(BASE_URL + "/order")
                        .header("Authorization", moderator.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new ReorderFeaturedRecipesRequest(List.of(1L)))))
                .andExpect(status().isForbidden());
        mvc.perform(delete(BASE_URL + "/1").header("Authorization", moderator.bearer()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Pin, atomic swap on non-deferrable uq_recipes_featured, version preservation, and public /recipes/featured parity")
    void pinSwapUnpinPreservesRecipeVersionAndSyncsWithPublicFeaturedEndpoint() throws Exception {
        String token = UUID.randomUUID().toString().substring(0, 6);
        long recipeA = insertRecipe("Bún chả Hà Nội " + token, "PUBLISHED", 7);
        long recipeB = insertRecipe("Chả cá Lã Vọng " + token, "PUBLISHED", 4);
        long pendingRecipe = insertRecipe("Món đang chờ duyệt " + token, "PENDING", 1);

        // Candidate search finds unpinned PUBLISHED recipes and excludes PENDING
        mvc.perform(get(BASE_URL + "/candidates")
                        .param("query", token)
                        .header("Authorization", admin.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        // Pinning PENDING recipe -> 422 FEATURED_LIMIT_EXCEEDED
        mvc.perform(post(BASE_URL)
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new PinFeaturedRecipeRequest(pendingRecipe, 1))))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("FEATURED_LIMIT_EXCEEDED"));

        // Pin recipeA -> 1, recipeB -> 2
        mvc.perform(post(BASE_URL)
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new PinFeaturedRecipeRequest(recipeA, 1))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].recipeId").value(recipeA))
                .andExpect(jsonPath("$[0].position").value(1));

        mvc.perform(post(BASE_URL)
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new PinFeaturedRecipeRequest(recipeB, 2))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        // Atomic swap [recipeB, recipeA] against non-deferrable uq_recipes_featured
        mvc.perform(put(BASE_URL + "/order")
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new ReorderFeaturedRecipesRequest(List.of(recipeB, recipeA)))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].recipeId").value(recipeB))
                .andExpect(jsonPath("$[0].position").value(1))
                .andExpect(jsonPath("$[1].recipeId").value(recipeA))
                .andExpect(jsonPath("$[1].position").value(2));

        // Verify recipes.version was NEVER incremented during pin or reorder!
        assertThat(jdbc.queryForObject("SELECT version FROM recipes WHERE id = ?", Integer.class, recipeA))
                .isEqualTo(7);
        assertThat(jdbc.queryForObject("SELECT version FROM recipes WHERE id = ?", Integer.class, recipeB))
                .isEqualTo(4);

        // Public GET /api/v1/recipes/featured immediately reflects the new order [recipeB, recipeA]
        mvc.perform(get("/api/v1/recipes/featured").param("limit", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(recipeB))
                .andExpect(jsonPath("$.items[1].id").value(recipeA));

        // Unpin recipeB -> 204 No Content and version still unchanged
        mvc.perform(delete(BASE_URL + "/" + recipeB).header("Authorization", admin.bearer()))
                .andExpect(status().isNoContent());

        assertThat(jdbc.queryForObject("SELECT version FROM recipes WHERE id = ?", Integer.class, recipeB))
                .isEqualTo(4);
        assertThat(jdbc.queryForObject("SELECT featured_position FROM recipes WHERE id = ?", Integer.class, recipeB))
                .isNull();
    }

    @Test
    @DisplayName("Slot collision returns 409 MODERATION_CONFLICT and 11th pin returns 422 FEATURED_LIMIT_EXCEEDED")
    void slotCollisionAndEleventhRecipeLimitEnforcement() throws Exception {
        String token = UUID.randomUUID().toString().substring(0, 6);
        List<Long> tenIds = new ArrayList<>();
        for (int pos = 1; pos <= 9; pos++) {
            long id = insertRecipe("Món nổi bật số " + pos + " " + token, "PUBLISHED", 0);
            tenIds.add(id);
            jdbc.update("UPDATE recipes SET featured_position = ? WHERE id = ?", pos, id);
        }
        long tenthCandidate = insertRecipe("Món ứng viên thứ 10 " + token, "PUBLISHED", 0);

        // 9 slots occupied -> pinning into occupied slot #1 returns 409 MODERATION_CONFLICT
        mvc.perform(post(BASE_URL)
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new PinFeaturedRecipeRequest(tenthCandidate, 1))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("MODERATION_CONFLICT"));

        // Pin tenthCandidate into free slot #10 -> 200 OK (now 10/10 slots full)
        mvc.perform(post(BASE_URL)
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new PinFeaturedRecipeRequest(tenthCandidate, 10))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(10));
        tenIds.add(tenthCandidate);

        // Pinning an 11th unpinned recipe when 10/10 slots are occupied -> 422 FEATURED_LIMIT_EXCEEDED
        long eleventhId = insertRecipe("Món thứ 11 " + token, "PUBLISHED", 0);
        mvc.perform(post(BASE_URL)
                        .header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new PinFeaturedRecipeRequest(eleventhId, 10))))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("FEATURED_LIMIT_EXCEEDED"));

        assertThat(tenIds).hasSize(10);
    }
}
