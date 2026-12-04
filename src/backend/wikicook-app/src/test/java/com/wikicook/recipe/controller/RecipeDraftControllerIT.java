package com.wikicook.recipe.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.recipe.support.RecipeFixtures;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Create, load and save the wizard document (060 contracts/openapi.yaml; T017, T029, T033). */
@SpringBootTest
@Import(AuthTestSupport.class)
@AutoConfigureMockMvc
class RecipeDraftControllerIT extends AbstractPostgresIT {

    @Autowired
    AuthTestSupport auth;


    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    ObjectMapper json;

    RecipeFixtures fx;

    @BeforeEach
    void setUp() {
        fx = new RecipeFixtures(jdbc);
    }

    ResultActions create(UUID clientDraftId, long user) throws Exception {
        return mvc.perform(post("/api/v1/recipes").header(HttpHeaders.AUTHORIZATION, auth.bearer(user)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"clientDraftId\":\"" + clientDraftId + "\"}"));
    }

    long newDraft() throws Exception {
        String body = create(UUID.randomUUID(), fx.user1).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("id").asLong();
    }

    ResultActions save(long id, Map<String, Object> doc, long user) throws Exception {
        return mvc.perform(put("/api/v1/recipes/{id}/draft", id).header(HttpHeaders.AUTHORIZATION, auth.bearer(user))
                .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(doc)));
    }

    JsonNode body(ResultActions result) throws Exception {
        return json.readTree(result.andReturn().getResponse().getContentAsString());
    }

    /** A document with only a title (FR-015). */
    Map<String, Object> doc(int version, String title) {
        Map<String, Object> general = new HashMap<>();
        general.put("title", title);
        Map<String, Object> doc = new LinkedHashMap<>();
        doc.put("version", version);
        doc.put("lastWizardStep", 1);
        doc.put("general", general);
        doc.put("ingredients", new ArrayList<>());
        doc.put("equipmentIds", new ArrayList<>());
        doc.put("steps", new ArrayList<>());
        doc.put("video", null);
        return doc;
    }

    static Map<String, Object> row(String group, Long ingredientId, String proposedName, String quantity, long unit) {
        Map<String, Object> row = new HashMap<>();
        row.put("groupName", group);
        row.put("ingredientId", ingredientId);
        row.put("proposedName", proposedName);
        row.put("quantityText", quantity);
        row.put("unitId", unit);
        row.put("note", null);
        row.put("optional", false);
        return row;
    }

    /** Everything submit needs except the cover. */
    @SuppressWarnings("unchecked")
    Map<String, Object> fullDoc(int version) {
        Map<String, Object> doc = doc(version, "Canh chua cá lóc");
        Map<String, Object> general = (Map<String, Object>) doc.get("general");
        general.put("description", "Canh chua miền Tây");
        general.put("cuisineId", fx.vietnam);
        general.put("categoryId", fx.soup);
        general.put("methodIds", List.of(fx.boil));
        general.put("tagIds", List.of(fx.quickTag));
        general.put("difficulty", "MEDIUM");
        general.put("prepTimeMinutes", 15);
        general.put("cookTimeMinutes", 25);
        general.put("servings", 4);
        doc.put("ingredients", List.of(row("Phần nước dùng", fx.fish, null, "1,5", fx.gram),
                row(null, fx.salt, null, "", fx.toTaste)));
        doc.put("equipmentIds", List.of(fx.riceCooker));
        doc.put("steps", List.of(Map.of("content", "Sơ chế cá."), Map.of("content", "Nấu nước dùng.",
                "timerSeconds", 900)));
        doc.put("video", Map.of("url", "https://youtu.be/dQw4w9WgXcQ"));
        return doc;
    }

    @Test
    void createTwiceSameId() throws Exception {
        UUID clientDraftId = UUID.randomUUID();
        JsonNode first = body(create(clientDraftId, fx.user1).andExpect(status().isCreated()));
        JsonNode second = body(create(clientDraftId, fx.user1).andExpect(status().isOk()));

        assertThat(second.get("id").asLong()).isEqualTo(first.get("id").asLong());
        assertThat(first.get("status").asText()).isEqualTo("DRAFT");
        assertThat(first.get("version").asInt()).isZero();
        assertThat(first.get("lastWizardStep").asInt()).isEqualTo(1);
        assertThat(first.get("issues").size()).isPositive();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM recipes WHERE client_draft_id = ?", Integer.class,
                clientDraftId)).isEqualTo(1);
        // the same UUID from another author is another draft
        create(clientDraftId, fx.user2).andExpect(status().isCreated());
    }

    @Test
    void createNeedsAClientDraftId() throws Exception {
        mvc.perform(post("/api/v1/recipes").header(HttpHeaders.AUTHORIZATION, auth.bearer(fx.user1)).contentType(MediaType.APPLICATION_JSON)
                .content("{}")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mvc.perform(post("/api/v1/recipes").header(HttpHeaders.AUTHORIZATION, auth.bearer(fx.user1)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"clientDraftId\":\"not-a-uuid\"}")).andExpect(status().isBadRequest());
    }

    @Test
    void saveIncompleteDraft() throws Exception {
        long id = newDraft();

        save(id, doc(0, "Canh"), fx.user1).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.version").value(1))
                .andExpect(jsonPath("$.general.title").value("Canh"))
                .andExpect(jsonPath("$.issues").isNotEmpty())
                .andExpect(jsonPath("$.issues[*].field").value(hasItem("general.cuisineId")))
                .andExpect(jsonPath("$.issues[*].field").value(hasItem("cover")))
                .andExpect(jsonPath("$.issues[*].code").value(hasItem("TOO_SHORT")));
    }

    @Test
    void savesTheWholeDocument() throws Exception {
        long id = newDraft();

        JsonNode saved = body(save(id, fullDoc(0), fx.user1).andExpect(status().isOk()));

        assertThat(saved.get("general").get("cuisineId").asLong()).isEqualTo(fx.vietnam);
        assertThat(saved.get("general").get("methodIds").get(0).asLong()).isEqualTo(fx.boil);
        assertThat(saved.get("general").get("tagIds").get(0).asLong()).isEqualTo(fx.quickTag);
        assertThat(saved.get("general").get("difficulty").asText()).isEqualTo("MEDIUM");
        assertThat(saved.get("equipmentIds").get(0).asLong()).isEqualTo(fx.riceCooker);
        assertThat(saved.get("ingredients").get(0).get("quantityText").asText()).isEqualTo("1,5");
        assertThat(saved.get("ingredients").get(0).get("ingredientName").asText()).isEqualTo("Cá lóc");
        assertThat(saved.get("steps").get(1).get("timerSeconds").asInt()).isEqualTo(900);
        assertThat(saved.get("video").get("url").asText()).isEqualTo("https://www.youtube.com/watch?v=dQw4w9WgXcQ");
        assertThat(saved.get("video").get("platform").asText()).isEqualTo("YOUTUBE");
        assertThat(saved.get("issues")).hasSize(1);
        assertThat(saved.get("issues").get(0).get("field").asText()).isEqualTo("cover");
        assertThat(jdbc.queryForObject("SELECT quantity FROM recipe_ingredients WHERE recipe_id = ? AND position = 1",
                java.math.BigDecimal.class, id)).isEqualByComparingTo("1.5");
        assertThat(jdbc.queryForObject("SELECT total_time_minutes FROM recipes WHERE id = ?", Integer.class, id))
                .isEqualTo(40);
    }

    @Test
    void keepsGroupsAndOrder() throws Exception {
        long id = newDraft();
        Map<String, Object> doc = fullDoc(0);
        doc.put("ingredients", List.of(row("Nước dùng", fx.fish, null, "1", fx.gram),
                row(null, fx.salt, null, "", fx.toTaste),
                row("Nước dùng", fx.onion, null, "1/2", fx.gram),
                row("Rau ăn kèm", null, "Bạc hà (dọc mùng) " + fx.slug("x"), "2", fx.gram)));
        doc.put("steps", List.of(Map.of("content", "Bước B"), Map.of("content", "Bước A")));

        JsonNode saved = body(save(id, doc, fx.user1).andExpect(status().isOk()));
        JsonNode loaded = body(mvc.perform(get("/api/v1/recipes/{id}/draft", id).header(HttpHeaders.AUTHORIZATION, auth.bearer(fx.user1)))
                .andExpect(status().isOk()));

        for (JsonNode result : List.of(saved, loaded)) {
            JsonNode rows = result.get("ingredients");
            assertThat(rows).hasSize(4);
            assertThat(rows.get(0).get("groupName").asText()).isEqualTo("Nước dùng");
            assertThat(rows.get(1).get("groupName").isNull()).isTrue();
            assertThat(rows.get(2).get("ingredientId").asLong()).isEqualTo(fx.onion);
            assertThat(rows.get(2).get("quantityText").asText()).isEqualTo("1/2");
            assertThat(rows.get(3).get("groupName").asText()).isEqualTo("Rau ăn kèm");
            assertThat(rows.get(3).get("proposed").asBoolean()).isTrue();
            assertThat(rows.get(3).get("ingredientId").asLong()).isPositive();
            assertThat(rows.get(3).get("ingredientName").asText()).startsWith("Bạc hà (dọc mùng)");
            assertThat(result.get("steps").get(0).get("content").asText()).isEqualTo("Bước B");
            assertThat(result.get("steps").get(1).get("content").asText()).isEqualTo("Bước A");
        }
        assertThat(jdbc.queryForList("SELECT position FROM recipe_ingredients WHERE recipe_id = ? ORDER BY position",
                Integer.class, id)).containsExactly(1, 2, 3, 4);
        assertThat(jdbc.queryForObject("""
                SELECT status FROM ingredients WHERE id = (SELECT ingredient_id FROM recipe_ingredients
                                                           WHERE recipe_id = ? AND position = 4)
                """, String.class, id)).isEqualTo("PROPOSED");

        // a second save replaces the rows instead of adding to them
        Map<String, Object> shorter = fullDoc(saved.get("version").asInt());
        save(id, shorter, fx.user1).andExpect(status().isOk()).andExpect(jsonPath("$.ingredients.length()").value(2));
        assertThat(jdbc.queryForObject("SELECT count(*) FROM recipe_ingredients WHERE recipe_id = ?", Integer.class,
                id)).isEqualTo(2);
    }

    @Test
    void getDraftReturnsIssues() throws Exception {
        long id = newDraft();
        save(id, fullDoc(0), fx.user1).andExpect(status().isOk());

        mvc.perform(get("/api/v1/recipes/{id}/draft", id).header(HttpHeaders.AUTHORIZATION, auth.bearer(fx.user1))).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.coverImageUrl").isEmpty())
                .andExpect(jsonPath("$.issues.length()").value(1))
                .andExpect(jsonPath("$.issues[0].step").value(1))
                .andExpect(jsonPath("$.issues[0].field").value("cover"))
                .andExpect(jsonPath("$.issues[0].code").value("REQUIRED"))
                .andExpect(jsonPath("$.updatedAt").isNotEmpty());
    }

    @Test
    void invalidDocumentIsRefusedWithIssues() throws Exception {
        long id = newDraft();
        Map<String, Object> doc = doc(0, "x".repeat(101));
        doc.put("video", Map.of("url", "https://vimeo.com/1"));

        save(id, doc, fx.user1).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.issues[0].field").value("general.title"))
                .andExpect(jsonPath("$.issues[1].field").value("video.url"))
                .andExpect(jsonPath("$.issues[1].step").value(5));
        assertThat(jdbc.queryForObject("SELECT version FROM recipes WHERE id = ?", Integer.class, id)).isZero();
    }

    @Test
    void missingPartsOfTheDocumentAreA400() throws Exception {
        long id = newDraft();
        Map<String, Object> doc = doc(0, "Canh chua");
        doc.remove("steps");
        save(id, doc, fx.user1).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        Map<String, Object> badStep = doc(0, "Canh chua");
        badStep.put("lastWizardStep", 7);
        save(id, badStep, fx.user1).andExpect(status().isBadRequest());
    }

    @Test
    void otherUserGets404() throws Exception {
        long id = newDraft();

        mvc.perform(get("/api/v1/recipes/{id}/draft", id).header(HttpHeaders.AUTHORIZATION, auth.bearer(fx.user2))).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
        save(id, doc(0, "Của người khác"), fx.user2).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/recipes/{id}/draft", 999_999_999L).header(HttpHeaders.AUTHORIZATION, auth.bearer(fx.user1)))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("NOT_FOUND"));
        assertThat(jdbc.queryForObject("SELECT title FROM recipes WHERE id = ?", String.class, id)).isNull();
    }

    @Test
    void staleVersionConflict() throws Exception {
        long id = newDraft();
        save(id, doc(0, "Bản trên điện thoại"), fx.user1).andExpect(status().isOk());

        save(id, doc(0, "Bản trên máy tính"), fx.user1).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("VERSION_CONFLICT"))
                .andExpect(jsonPath("$.current.id").value(id))
                .andExpect(jsonPath("$.current.version").value(1))
                .andExpect(jsonPath("$.current.general.title").value("Bản trên điện thoại"))
                .andExpect(jsonPath("$.current.updatedAt").isNotEmpty());
        assertThat(jdbc.queryForObject("SELECT title FROM recipes WHERE id = ?", String.class, id))
                .isEqualTo("Bản trên điện thoại");

        // "Giữ bản của tôi" = resend with the server version
        save(id, doc(1, "Bản trên máy tính"), fx.user1).andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(2));
    }

    @Test
    void sameContentStaleVersionIsOk() throws Exception {
        long id = newDraft();
        Map<String, Object> doc = fullDoc(0);
        doc.put("ingredients", List.of(row("Rau", null, "Lá giang " + fx.slug("same"), "1", fx.gram),
                row(null, fx.fish, null, " 2 ", fx.gram)));
        save(id, doc, fx.user1).andExpect(status().isOk()).andExpect(jsonPath("$.version").value(1));

        // the same request again (double click, retry after a timeout): version 0 is stale but nothing changed
        save(id, doc, fx.user1).andExpect(status().isOk()).andExpect(jsonPath("$.version").value(1));
        assertThat(jdbc.queryForObject("SELECT version FROM recipes WHERE id = ?", Integer.class, id)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM ingredients WHERE name LIKE ?", Integer.class,
                "Lá giang " + fx.slug("same"))).isEqualTo(1);
    }

    @Test
    void lastWizardStepRestored() throws Exception {
        long id = newDraft();
        Map<String, Object> doc = doc(0, "Canh chua");
        doc.put("lastWizardStep", 4);
        save(id, doc, fx.user1).andExpect(status().isOk());

        mvc.perform(get("/api/v1/recipes/{id}/draft", id).header(HttpHeaders.AUTHORIZATION, auth.bearer(fx.user1))).andExpect(status().isOk())
                .andExpect(jsonPath("$.lastWizardStep").value(4))
                .andExpect(jsonPath("$.general.title").value("Canh chua"));
    }

    @Test
    void cannotEditPending() throws Exception {
        long pending = fx.draft(fx.user1).status("PENDING").create();

        save(pending, doc(0, "Sửa khi đang chờ duyệt"), fx.user1).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("NOT_EDITABLE"));
        long published = fx.draft(fx.user1).status("PUBLISHED").create();
        save(published, doc(0, "Sửa bài đã đăng"), fx.user1).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("NOT_EDITABLE"));
        // the author can still read it (the wizard opens read-only, T034)
        mvc.perform(get("/api/v1/recipes/{id}/draft", pending).header(HttpHeaders.AUTHORIZATION, auth.bearer(fx.user1))).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void unverifiedAuthorSavesButCannotSubmit() throws Exception {
        long author = fx.newUser("Chưa xác minh");
        jdbc.update("UPDATE users SET email_verified_at = NULL WHERE id = ?", author);
        long id = fx.draft(author).complete().create();
        int version = jdbc.queryForObject("SELECT version FROM recipes WHERE id = ?", Integer.class, id);

        mvc.perform(post("/api/v1/recipes/{id}/submit", id).header(HttpHeaders.AUTHORIZATION, auth.bearer(author))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"version\":" + version + "}"))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("EMAIL_NOT_VERIFIED"));
        assertThat(jdbc.queryForObject("SELECT status FROM recipes WHERE id = ?", String.class, id))
                .isEqualTo("DRAFT");
    }

    @Test
    void submitWithdrawEndToEnd() throws Exception {
        long id = fx.draft(fx.user1).complete().create();
        int version = jdbc.queryForObject("SELECT version FROM recipes WHERE id = ?", Integer.class, id);

        mvc.perform(post("/api/v1/recipes/{id}/submit", id).header(HttpHeaders.AUTHORIZATION, auth.bearer(fx.user1))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"version\":" + version + "}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PENDING"));
        mvc.perform(post("/api/v1/recipes/{id}/submit", id).header(HttpHeaders.AUTHORIZATION, auth.bearer(fx.user1))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"version\":" + version + "}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PENDING"));
        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM recipe_status_history
                WHERE recipe_id = ? AND from_status = 'DRAFT' AND to_status = 'PENDING' AND actor_id = ?
                """, Integer.class, id, fx.user1)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT submitted_at IS NOT NULL FROM recipes WHERE id = ?", Boolean.class, id))
                .isTrue();

        mvc.perform(post("/api/v1/recipes/{id}/withdraw", id).header(HttpHeaders.AUTHORIZATION, auth.bearer(fx.user2)))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/recipes/{id}/withdraw", id).header(HttpHeaders.AUTHORIZATION, auth.bearer(fx.user1)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DRAFT"));
        mvc.perform(post("/api/v1/recipes/{id}/withdraw", id).header(HttpHeaders.AUTHORIZATION, auth.bearer(fx.user1)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DRAFT"));
        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM recipe_status_history WHERE recipe_id = ? AND to_status = 'DRAFT'
                """, Integer.class, id)).isEqualTo(1);
    }

    @Test
    void submitIncompleteIs422() throws Exception {
        long id = newDraft();
        mvc.perform(post("/api/v1/recipes/{id}/submit", id).header(HttpHeaders.AUTHORIZATION, auth.bearer(fx.user1))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"version\":0}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("INCOMPLETE"))
                .andExpect(jsonPath("$.issues[*].field").value(hasItem("general.title")));
        mvc.perform(post("/api/v1/recipes/{id}/submit", id).header(HttpHeaders.AUTHORIZATION, auth.bearer(fx.user1))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void anotherAuthorsProposalCannotBeUsed() throws Exception {
        long theirs = fx.proposedIngredient("Lá giang " + fx.slug("p"), fx.user2);
        long id = newDraft();
        Map<String, Object> doc = fullDoc(0);
        doc.put("ingredients", List.of(row(null, theirs, null, "1", fx.gram)));

        save(id, doc, fx.user1).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.issues[0].field").value("ingredients[0].ingredientId"))
                .andExpect(jsonPath("$.issues[0].code").value("UNKNOWN_OPTION"))
                .andExpect(jsonPath("$.issues[*].code").value(not(hasItem("REQUIRED"))));
    }
}
