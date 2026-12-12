package com.wikicook.nutrition.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.nutrition.NutritionSeed;
import com.wikicook.nutrition.domain.EstimateValues;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.nutrition.service.EstimationInputBuilder;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import com.wikicook.support.AuthTestSupport.SignedIn;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/** T063: the five admin endpoints, their audit rows and who may call them (US7-1, US7-5, US7-6, FR-023 – FR-027). */
@SpringBootTest(properties = "wikicook.ai.nutrition.worker-enabled=false")
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class NutritionAdminControllerIT extends AbstractPostgresIT {

    private static final String BASE = "/api/v1/admin/nutrition";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    AuthTestSupport support;

    @Autowired
    RecipeNutritionRepository rows;

    @Autowired
    EstimationInputBuilder inputs;

    private NutritionSeed seed;
    private SignedIn admin;
    private String unique;

    @BeforeEach
    void setUp() {
        seed = new NutritionSeed(jdbc);
        admin = support.signedIn(Role.ADMINISTRATOR, AccountStatus.ACTIVE, true);
        unique = "Zq" + System.nanoTime();
    }

    private long recipe(String title) {
        long id = seed.recipeA();
        jdbc.update("UPDATE recipes SET title = ? WHERE id = ?", title, id);
        return id;
    }

    private long estimated(String title, int kcal) {
        long id = recipe(title);
        String fp = inputs.build(id).orElseThrow().fingerprint();
        rows.upsertCalculating(id, fp);
        rows.writeResultIfFingerprint(id, fp, new EstimateValues(kcal, 20, 40, 10, List.of(), false, "{}"),
                Instant.now());
        return id;
    }

    private long audits(String action, long recipeId) {
        return jdbc.queryForObject("SELECT count(*) FROM audit_logs WHERE action = ? AND target_id = ?", Long.class,
                action, recipeId);
    }

    @Test
    void listsDerivedStatusesAndFiltersByStatusAndUnaccentedName() throws Exception { // US7-1
        long available = estimated("Phở bò " + unique, 520);
        long hidden = estimated("Bún chả " + unique, 600);
        jdbc.update("UPDATE recipe_nutrition SET is_hidden = true, hidden_reason = 'sai' WHERE recipe_id = ?", hidden);
        long failed = recipe("Canh chua " + unique);
        String fp = inputs.build(failed).orElseThrow().fingerprint();
        rows.upsertCalculating(failed, fp);
        rows.markFailedIfFingerprint(failed, fp, FailureReason.AI_ERROR);
        jdbc.update("INSERT INTO ai_requests (feature, trigger, outcome, called_llm, counted, reason, recipe_id)"
                + " VALUES ('NUTRITION', 'APPROVAL', 'FAILED', true, false, 'AI_ERROR', ?)", failed);
        long none = recipe("Gỏi cuốn " + unique);

        mvc.perform(get(BASE).param("q", unique).param("size", "50").header("Authorization", admin.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(4))
                .andExpect(jsonPath("$.items[?(@.recipeId == " + available + ")].status").value("AVAILABLE"))
                .andExpect(jsonPath("$.items[?(@.recipeId == " + available + ")].kcal").value(520))
                .andExpect(jsonPath("$.items[?(@.recipeId == " + hidden + ")].status").value("HIDDEN"))
                .andExpect(jsonPath("$.items[?(@.recipeId == " + hidden + ")].hiddenReason").value("sai"))
                .andExpect(jsonPath("$.items[?(@.recipeId == " + failed + ")].status").value("FAILED"))
                .andExpect(jsonPath("$.items[?(@.recipeId == " + failed + ")].lastOutcome").value("FAILED"))
                .andExpect(jsonPath("$.items[?(@.recipeId == " + failed + ")].lastReason").value("AI_ERROR"))
                .andExpect(jsonPath("$.items[?(@.recipeId == " + none + ")].status").value("NO_DATA"))
                .andExpect(jsonPath("$.items[?(@.recipeId == " + none + ")].queued").value(false));

        mvc.perform(get(BASE).param("q", unique).param("status", "FAILED").header("Authorization", admin.bearer()))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.items[0].recipeId").value(failed));

        mvc.perform(get(BASE).param("q", "pho bo " + unique.toLowerCase()).header("Authorization", admin.bearer()))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.items[0].recipeId").value(available))
                .andExpect(jsonPath("$.size").value(20));
    }

    @Test
    void sizeAbove50IsRefused() throws Exception {
        mvc.perform(get(BASE).param("size", "51").header("Authorization", admin.bearer()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void attemptsAreNewestFirstWithinThirtyDaysWithTheActorName() throws Exception {
        long id = estimated("Cá kho " + unique, 450);
        jdbc.update("INSERT INTO ai_requests (feature, trigger, outcome, called_llm, counted, recipe_id, created_at)"
                + " VALUES ('NUTRITION', 'APPROVAL', 'SUCCESS', true, false, ?, now() - interval '40 days')", id);
        jdbc.update("INSERT INTO ai_requests (feature, trigger, outcome, called_llm, counted, recipe_id, created_at)"
                + " VALUES ('NUTRITION', 'APPROVAL', 'SUCCESS', true, false, ?, now() - interval '2 days')", id);
        jdbc.update("INSERT INTO ai_requests (feature, trigger, outcome, called_llm, counted, reason, recipe_id,"
                + " actor_id) VALUES ('NUTRITION', 'ADMIN_RECALC', 'REJECTED', true, false, 'MALFORMED', ?, ?)",
                id, admin.userId());

        mvc.perform(get(BASE + "/{id}/attempts", id).header("Authorization", admin.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].trigger").value("ADMIN_RECALC"))
                .andExpect(jsonPath("$[0].reason").value("MALFORMED"))
                .andExpect(jsonPath("$[0].actorName").isNotEmpty())
                .andExpect(jsonPath("$[1].trigger").value("APPROVAL"));
    }

    @Test
    void recalculateHideAndUnhideEachWriteOneAuditRow() throws Exception { // US7-6
        long id = estimated("Gà kho " + unique, 450);

        mvc.perform(post(BASE + "/{id}/recalculate", id).header("Authorization", admin.bearer()))
                .andExpect(status().isAccepted());
        mvc.perform(post(BASE + "/{id}/recalculate", id).header("Authorization", admin.bearer()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ALREADY_QUEUED"));
        mvc.perform(post(BASE + "/{id}/hide", id).header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"reason\":\"Số liệu sai\"}"))
                .andExpect(status().isNoContent());
        mvc.perform(post(BASE + "/{id}/hide", id).header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"reason\":\"" + "x".repeat(301) + "\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post(BASE + "/{id}/unhide", id).header("Authorization", admin.bearer()))
                .andExpect(status().isNoContent());

        assertThat(audits("NUTRITION_RECALC_REQUESTED", id)).isEqualTo(1);
        assertThat(audits("NUTRITION_HIDDEN", id)).isEqualTo(1);
        assertThat(audits("NUTRITION_UNHIDDEN", id)).isEqualTo(1);
        assertThat(rows.findById(id).orElseThrow().hidden()).isFalse();
    }

    @Test
    void recalculateOfANonPublishedRecipeIs422AndHideWithoutEstimateIs404() throws Exception {
        long archived = recipe("Lưu trữ " + unique);
        jdbc.update("UPDATE recipes SET status = 'ARCHIVED' WHERE id = ?", archived);
        long none = recipe("Chưa tính " + unique);

        mvc.perform(post(BASE + "/{id}/recalculate", archived).header("Authorization", admin.bearer()))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("RECIPE_NOT_PUBLISHED"));
        mvc.perform(post(BASE + "/{id}/hide", none).header("Authorization", admin.bearer())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"reason\":\"Sai\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NO_ESTIMATE"));
    }

    @Test
    void onlyAdministratorsMayCall() throws Exception { // US7-5, FR-027
        for (Role role : List.of(Role.MEMBER, Role.CONTRIBUTOR, Role.MODERATOR)) {
            SignedIn other = support.signedIn(role, AccountStatus.ACTIVE, true);
            mvc.perform(get(BASE).header("Authorization", other.bearer())).andExpect(status().isForbidden());
            mvc.perform(post(BASE + "/1/recalculate").header("Authorization", other.bearer()))
                    .andExpect(status().isForbidden());
        }
        mvc.perform(get(BASE)).andExpect(status().isUnauthorized());
    }
}
