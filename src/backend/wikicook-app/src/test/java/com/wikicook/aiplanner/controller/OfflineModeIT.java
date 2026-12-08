package com.wikicook.aiplanner.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.ai.llm.LlmClient;
import com.wikicook.ai.llm.OfflineLlmClient;
import com.wikicook.aiplanner.dto.GenerateRequest;
import com.wikicook.aiplanner.dto.GenerationConstraints;
import com.wikicook.aiplanner.repository.EligibleRecipeQuery;
import com.wikicook.aiplanner.support.RecipeFixtures;
import com.wikicook.aiplanner.support.RecipeSeed;
import com.wikicook.mealplan.domain.DietType;
import com.wikicook.mealplan.domain.Meal;
import com.wikicook.mealplan.service.WeekCalendar;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import com.wikicook.support.HeaderCurrentUser;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/**
 * T076: with the real offline clients (no fakes) an empty week of 21 meals gets a backup draft in at most 2 s, every
 * dish allowed by the hard rules, no recipe twice, and the hourly allowance untouched (US6-1, US6-4, SC-002a);
 * "Gợi ý cho bạn" still works because it calls no provider (FR-033, FR-037).
 */
@SpringBootTest(properties = "wikicook.ai.mode=offline")
@AutoConfigureMockMvc
@Import({HeaderCurrentUser.class, AuthTestSupport.class})
class OfflineModeIT extends AbstractPostgresIT {

    private static final Duration SC_002A = Duration.ofSeconds(2);

    @Autowired
    MockMvc mvc;

    @Autowired
    AuthTestSupport authSupport;

    @Autowired
    ObjectMapper json;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    LlmClient llm;

    @Autowired
    EligibleRecipeQuery eligibleQuery;

    private RecipeSeed.Seeded seed;
    private final long user = 4100;
    private final LocalDate nextWeek = WeekCalendar.currentWeekStart(Clock.systemUTC()).plusWeeks(1);

    @BeforeEach
    void seed() {
        authSupport.createUserWithId(user);
        RecipeFixtures.clear(jdbc);
        seed = RecipeSeed.seed(new RecipeFixtures(jdbc));
    }

    private int remaining() throws Exception {
        MvcResult result = mvc.perform(get("/api/v1/ai-planner/weeks/{weekStart}/options", nextWeek)
                        .header(HeaderCurrentUser.HEADER, user))
                .andExpect(status().isOk())
                .andReturn();
        return json.readTree(result.getResponse().getContentAsString()).path("remaining").asInt();
    }

    @Test
    void emptyWeekGetsAValidBackupDraftWithinTwoSecondsWithoutCounting_US6_1_SC_002a() throws Exception {
        assertThat(llm).isInstanceOf(OfflineLlmClient.class);
        GenerationConstraints constraints = new GenerationConstraints(Set.of(seed.peanutAllergen()), Set.of(),
                DietType.NONE, 2, null, Set.of());
        GenerateRequest request = new GenerateRequest(UUID.randomUUID(), EnumSet.allOf(DayOfWeek.class),
                EnumSet.allOf(Meal.class), constraints);
        int before = remaining();

        long start = System.nanoTime();
        MvcResult result = mvc.perform(post("/api/v1/ai-planner/weeks/{weekStart}/generations", nextWeek)
                        .header(HeaderCurrentUser.HEADER, user)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mode").value("AUTO"))
                .andExpect(jsonPath("$.notice").value("AUTO_NO_AI"))
                .andReturn();
        Duration took = Duration.ofNanos(System.nanoTime() - start);

        assertThat(took).isLessThanOrEqualTo(SC_002A);
        JsonNode draft = json.readTree(result.getResponse().getContentAsString());
        JsonNode items = draft.path("items");
        assertThat(items.size() + draft.path("chooseSlots").size()).isEqualTo(21);
        assertThat(items.size()).isPositive();

        Map<Meal, List<Long>> eligible = eligibleQuery.eligibleByMeal(EnumSet.allOf(Meal.class),
                constraints.restrictions(), null);
        Set<Long> seen = new HashSet<>();
        for (JsonNode item : items) {
            Meal meal = Meal.valueOf(item.path("meal").asText());
            long recipeId = item.path("recipeId").asLong();
            assertThat(eligible.get(meal)).as("hard rules for %s", item).contains(recipeId);
            assertThat(seen.add(recipeId)).as("recipe %d twice", recipeId).isTrue();
            assertThat(item.path("source").asText()).isEqualTo("AUTO");
        }
        // alternatives for the swap button, also on a backup draft (FR-039)
        JsonNode alternatives = draft.path("alternatives");
        assertThat(alternatives.size()).isEqualTo(21);
        for (JsonNode slot : alternatives) {
            assertThat(slot.path("options").size()).isPositive();
            for (JsonNode option : slot.path("options")) {
                assertThat(seen).as("alternative %s already in the draft", option).doesNotContain(
                        option.path("recipeId").asLong());
                assertThat(eligible.get(Meal.valueOf(slot.path("meal").asText())))
                        .contains(option.path("recipeId").asLong());
            }
        }
        assertThat(draft.path("remaining").asInt()).isEqualTo(before);
        assertThat(remaining()).isEqualTo(before);
        // no provider is called offline, so the daily cap is not used up either (FR-025a)
        assertThat(jdbc.queryForMap("SELECT outcome, called_llm, counted FROM ai_requests WHERE user_id = ?"
                + " ORDER BY id DESC LIMIT 1", user))
                .containsEntry("outcome", "AUTO_DRAFT")
                .containsEntry("called_llm", false)
                .containsEntry("counted", false);
    }

    @Test
    void suggestionsNeedNoProviderSoTheyWorkOffline_FR_033_FR_037() throws Exception {
        MvcResult result = mvc.perform(get("/api/v1/ai-planner/weeks/{weekStart}/suggestions", nextWeek)
                        .header(HeaderCurrentUser.HEADER, user)
                        .param("day", "TUESDAY")
                        .param("meal", "LUNCH"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode items = json.readTree(result.getResponse().getContentAsString()).path("items");
        assertThat(items.size()).isBetween(1, 5);
        List<Long> lunch = eligibleQuery.eligibleByMeal(EnumSet.of(Meal.LUNCH), new GenerationConstraints(Set.of(),
                Set.of(), DietType.NONE, 2, null, Set.of()).restrictions(), null).get(Meal.LUNCH);
        items.forEach(item -> assertThat(lunch).contains(item.path("recipeId").asLong()));
    }
}
