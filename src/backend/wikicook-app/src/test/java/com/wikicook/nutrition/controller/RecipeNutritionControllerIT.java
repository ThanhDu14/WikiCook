package com.wikicook.nutrition.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.wikicook.nutrition.NutritionSeed;
import com.wikicook.nutrition.domain.DietLabel;
import com.wikicook.nutrition.domain.EstimateValues;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/** T038: the public read of an estimate (US1-1, US1-4, contracts/openapi.yaml getRecipeNutrition). */
@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class RecipeNutritionControllerIT extends AbstractPostgresIT {

    private static final String FP = "c".repeat(64);

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    RecipeNutritionRepository rows;

    @Autowired
    AuthTestSupport auth;

    private NutritionSeed seed;

    @BeforeEach
    void setUp() {
        seed = new NutritionSeed(jdbc);
    }

    private long available(boolean lowConfidence) {
        long id = seed.recipeA();
        rows.upsertCalculating(id, FP);
        rows.writeResultIfFingerprint(id, FP, new EstimateValues(520, 30, 60, 15,
                List.of(DietLabel.DAIRY_FREE, DietLabel.NUT_FREE), lowConfidence,
                "{\"toTaste\":[\"Muối\"],\"optional\":[]}"), Instant.parse("2026-11-25T03:00:00Z"));
        return id;
    }

    private String body(long recipeId) throws Exception {
        return mvc.perform(get("/api/v1/recipes/{id}/nutrition", recipeId)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    @Test
    void guestReadsTheEstimatePerServing() throws Exception { // US1-1
        long id = available(true);

        mvc.perform(get("/api/v1/recipes/{id}/nutrition", id))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "public, max-age=60"))
                .andExpect(jsonPath("$.recipeId").value(id))
                .andExpect(jsonPath("$.state").value("AVAILABLE"))
                .andExpect(jsonPath("$.servings").value(4))
                .andExpect(jsonPath("$.kcal").value(520))
                .andExpect(jsonPath("$.proteinG").value(30))
                .andExpect(jsonPath("$.carbsG").value(60))
                .andExpect(jsonPath("$.fatG").value(15))
                .andExpect(jsonPath("$.lowConfidence").value(true))
                .andExpect(jsonPath("$.dietLabels[0]").value("DAIRY_FREE"))
                .andExpect(jsonPath("$.dietLabels[1]").value("NUT_FREE"))
                .andExpect(jsonPath("$.excluded.toTaste[0]").value("Muối"))
                .andExpect(jsonPath("$.excluded.optional").isEmpty())
                .andExpect(jsonPath("$.computedAt").value("2026-11-25T03:00:00Z"));
    }

    @Test
    void noRowYetIsNoData() throws Exception {
        long id = seed.recipeA();

        mvc.perform(get("/api/v1/recipes/{id}/nutrition", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("NO_DATA"))
                .andExpect(jsonPath("$.lowConfidence").value(false))
                .andExpect(jsonPath("$.dietLabels").isEmpty())
                .andExpect(jsonPath("$.excluded.toTaste").isEmpty())
                .andExpect(jsonPath("$.excluded.optional").isEmpty());
    }

    @Test
    void calculatingHasNoNumbers() throws Exception { // US1-3
        long id = seed.recipeA();
        rows.upsertCalculating(id, FP);

        mvc.perform(get("/api/v1/recipes/{id}/nutrition", id))
                .andExpect(jsonPath("$.state").value("CALCULATING"))
                .andExpect(jsonPath("$.kcal").doesNotExist());
    }

    @Test
    void aFailedEstimateNeverShowsWhy() throws Exception { // US1-4
        long id = seed.recipeA();
        rows.upsertCalculating(id, FP);
        rows.markFailedIfFingerprint(id, FP, FailureReason.MACRO_MISMATCH);

        String json = body(id);

        assertThat(json).contains("\"state\":\"NO_DATA\"")
                .doesNotContain("lastError").doesNotContain("MACRO_MISMATCH").doesNotContain("hiddenReason")
                .doesNotContain(FP);
    }

    @Test
    void aHiddenEstimateIsNoDataWithoutLabelsOrReason() throws Exception { // US7-4
        long id = available(false);
        long admin = seed.admin();
        jdbc.update("UPDATE recipe_nutrition SET is_hidden = true, hidden_reason = 'Số liệu sai lệch', hidden_by = ?"
                + " WHERE recipe_id = ?", admin, id);

        String json = body(id);

        assertThat(json).contains("\"state\":\"NO_DATA\"").contains("\"dietLabels\":[]")
                .doesNotContain("Số liệu sai lệch").doesNotContain("hiddenReason").doesNotContain("520");
    }

    @Test
    void aSignedInReaderGetsAPrivateCopy() throws Exception {
        long id = available(false);
        long user = seed.user("MEMBER");

        mvc.perform(get("/api/v1/recipes/{id}/nutrition", id)
                        .header("Authorization", "Bearer " + auth.jwt(user, auth.session(user))))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.state").value("AVAILABLE"));
    }

    @Test
    void anUnpublishedRecipeIsNotFound() throws Exception {
        long draft = seed.recipe("Bản nháp", "DRAFT", 2, seed.line(seed.ingredient("Gạo", "PLANT"), "100", seed.gram));

        mvc.perform(get("/api/v1/recipes/{id}/nutrition", draft))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RECIPE_NOT_FOUND"));
    }

    @Test
    void anUnknownRecipeIsNotFound() throws Exception {
        mvc.perform(get("/api/v1/recipes/{id}/nutrition", Long.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RECIPE_NOT_FOUND"));
    }

    @Test
    void aNonPositiveIdIsAValidationError() throws Exception {
        mvc.perform(get("/api/v1/recipes/{id}/nutrition", 0))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }
}
