package com.wikicook.nutrition.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.nutrition.NutritionSeed;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** T044: allergen warnings come from the catalogue only, whatever the AI did (US4-1, US4-4, US4-5, FR-017, FR-018). */
@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class RecipeAllergensControllerIT extends AbstractPostgresIT {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    ObjectMapper json;

    @Autowired
    AuthTestSupport auth;

    private NutritionSeed seed;

    @BeforeEach
    void setUp() {
        seed = new NutritionSeed(jdbc);
    }

    private MockHttpServletRequestBuilder allergens(long recipeId) {
        return get("/api/v1/recipes/{id}/allergens", recipeId);
    }

    private String bearer(long userId) {
        return "Bearer " + auth.jwt(userId, auth.session(userId));
    }

    private JsonNode read(MockHttpServletRequestBuilder request) throws Exception {
        return json.readTree(mvc.perform(request).andExpect(status().isOk()).andReturn().getResponse()
                .getContentAsString());
    }

    private static List<String> codes(JsonNode body) {
        List<String> codes = new ArrayList<>();
        body.get("allergens").forEach(item -> codes.add(item.get("code").asText()));
        return codes;
    }

    private String nameOf(String code) {
        return jdbc.queryForObject("SELECT name_vi FROM allergens WHERE code = ?", String.class, code);
    }

    @Test
    void everyAllergenOnceFromEveryIngredientIncludingOptionalOnes() throws Exception { // US4-1
        long c = seed.recipeC(); // milk, and peanut on an optional line
        jdbc.update("""
                INSERT INTO recipe_ingredients (recipe_id, ingredient_id, quantity, unit_id, is_optional, position)
                VALUES (?, ?, 50, ?, false, 4)
                """, c, seed.ingredient("Sữa đặc", "DAIRY", "MILK"), seed.gram);

        JsonNode body = read(allergens(c));

        assertThat(body.get("recipeId").asLong()).isEqualTo(c);
        assertThat(codes(body)).containsExactlyInAnyOrder("MILK", "PEANUT");
        body.get("allergens").forEach(item -> {
            assertThat(item.get("name").asText()).isEqualTo(nameOf(item.get("code").asText()));
            assertThat(item.has("inMyProfile")).as("guest").isFalse();
        });
        assertThat(jdbc.queryForObject("SELECT count(*) FROM recipe_nutrition WHERE recipe_id = ?", Integer.class, c))
                .as("no estimate needed").isZero();
    }

    @Test
    void aGuestGetsACacheableAnswer() throws Exception {
        mvc.perform(allergens(seed.recipeC()))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "public, max-age=60"))
                // else a browser answers the same URL, now with a token, from the guest's cached list (FR-018)
                .andExpect(header().stringValues("Vary", hasItem("Authorization")));
    }

    @Test
    void aSignedInUserSeesTheirOwnAllergensMarked() throws Exception { // US4-4, FR-018
        long c = seed.recipeC();
        long allergy = seed.allergyUser();

        mvc.perform(allergens(c).header("Authorization", bearer(allergy)))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.allergens[?(@.code == 'PEANUT')].inMyProfile").value(true))
                .andExpect(jsonPath("$.allergens[?(@.code == 'MILK')].inMyProfile").value(false));
    }

    @Test
    void aCatalogueChangeShowsAtOnceWithoutAnyAiCall() throws Exception { // US4-5
        long a = seed.recipeA(); // gluten only
        int attempts = jdbc.queryForObject("SELECT count(*) FROM ai_requests", Integer.class);
        assertThat(codes(read(allergens(a)))).containsExactly("GLUTEN");

        jdbc.update("""
                INSERT INTO ingredient_allergens (ingredient_id, allergen_id)
                SELECT ingredient_id, ? FROM recipe_ingredients WHERE recipe_id = ? AND position = 2
                """, seed.allergen("SOY"), a);

        assertThat(codes(read(allergens(a)))).containsExactlyInAnyOrder("GLUTEN", "SOY");
        assertThat(jdbc.queryForObject("SELECT count(*) FROM ai_requests", Integer.class)).isEqualTo(attempts);
    }

    @Test
    void noAllergenIsAnEmptyList() throws Exception { // US4-2: the UI words it, never "allergen-free"
        long b = seed.recipeB();

        mvc.perform(allergens(b)).andExpect(status().isOk()).andExpect(jsonPath("$.allergens").isEmpty());
    }

    @Test
    void anUnpublishedOrUnknownRecipeIsNotFound() throws Exception {
        long draft = seed.recipe("Bản nháp", "DRAFT", 2,
                seed.line(seed.ingredient("Bột mì", "PLANT", "GLUTEN"), "100", seed.gram));

        mvc.perform(allergens(draft)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RECIPE_NOT_FOUND"));
        mvc.perform(allergens(Long.MAX_VALUE)).andExpect(status().isNotFound());
    }
}
