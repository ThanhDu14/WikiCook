package com.wikicook.aiplanner.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.ai.testing.FakeLlmClient;
import com.wikicook.ai.testing.MutableClock;
import com.wikicook.aiplanner.domain.Candidate;
import com.wikicook.aiplanner.dto.ConfirmRequest;
import com.wikicook.aiplanner.dto.GenerateRequest;
import com.wikicook.aiplanner.dto.GenerationConstraints;
import com.wikicook.aiplanner.repository.EligibleRecipeQuery;
import com.wikicook.aiplanner.service.CandidateService;
import com.wikicook.aiplanner.support.AiPlannerItBeans;
import com.wikicook.aiplanner.support.RecipeFixtures;
import com.wikicook.aiplanner.support.RecipeSeed;
import com.wikicook.mealplan.domain.DietType;
import com.wikicook.mealplan.domain.ItemSource;
import com.wikicook.mealplan.domain.Meal;
import com.wikicook.mealplan.service.WeekCalendar;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import com.wikicook.support.HeaderCurrentUser;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

/**
 * T077: {@code DELETE /api/v1/ai-planner/generations/{requestId}} (research R9). A running generation stops and is
 * not counted (US1-4, US5-4); an AI draft the client never saw is given back within ten minutes (edge case "mất
 * mạng"); anything else is a 204 that changes nothing.
 */
@SpringBootTest(properties = "wikicook.ai.mode=mock")
@AutoConfigureMockMvc
@Import({AiPlannerItBeans.class, HeaderCurrentUser.class, AuthTestSupport.class})
class CancelGenerationIT extends AbstractPostgresIT {

    private static final AtomicLong NEXT_USER = new AtomicLong(4200);

    @Autowired
    MockMvc mvc;

    @Autowired
    AuthTestSupport authSupport;

    @Autowired
    ObjectMapper json;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    FakeLlmClient llm;

    @Autowired
    MutableClock clock;

    @Autowired
    EligibleRecipeQuery eligibleQuery;

    @Autowired
    CandidateService candidateService;


    private long user;
    private Instant start;
    private LocalDate nextWeek;

    @BeforeEach
    void seed() {
        RecipeFixtures.clear(jdbc);
        RecipeSeed.seed(new RecipeFixtures(jdbc));
        user = NEXT_USER.incrementAndGet();
        authSupport.createUserWithId(user); // StubCurrentUser used to create the row on every request
        start = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        clock.set(start);
        nextWeek = WeekCalendar.currentWeekStart(Clock.fixed(start, ZoneOffset.UTC)).plusWeeks(1);
    }

    private static GenerateRequest monday() {
        return new GenerateRequest(UUID.randomUUID(), Set.of(DayOfWeek.MONDAY), EnumSet.allOf(Meal.class),
                new GenerationConstraints(Set.of(), Set.of(), DietType.NONE, 2, null, Set.of()));
    }

    /** A valid reply: a different-ranked candidate per meal. */
    private String replyFor(GenerateRequest request) {
        Map<Meal, Integer> perMeal = new EnumMap<>(Meal.class);
        request.meals().forEach(meal -> perMeal.put(meal, 1));
        Map<Meal, List<Candidate>> candidates = candidateService.candidates(
                eligibleQuery.eligibleByMeal(request.meals(), request.constraints().restrictions(), null), perMeal,
                request.constraints(), request.seed());
        List<String> slots = new ArrayList<>();
        int i = 0;
        for (Meal meal : Meal.values()) {
            long id = candidates.get(meal).get(i++).recipeId();
            slots.add("{\"day\":\"MONDAY\",\"meal\":\"%s\",\"recipeId\":%d}".formatted(meal, id));
        }
        return "{\"slots\":[" + String.join(",", slots) + "]}";
    }

    private ResultActions generate(GenerateRequest request) throws Exception {
        return mvc.perform(post("/api/v1/ai-planner/weeks/{weekStart}/generations", nextWeek)
                .header(HeaderCurrentUser.HEADER, user)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(request)));
    }

    private ResultActions cancel(UUID requestId, long caller) throws Exception {
        return mvc.perform(delete("/api/v1/ai-planner/generations/{requestId}", requestId)
                .header(HeaderCurrentUser.HEADER, caller));
    }

    private int remaining() throws Exception {
        MvcResult result = mvc.perform(get("/api/v1/ai-planner/weeks/{weekStart}/options", nextWeek)
                        .header(HeaderCurrentUser.HEADER, user))
                .andExpect(status().isOk())
                .andReturn();
        return json.readTree(result.getResponse().getContentAsString()).path("remaining").asInt();
    }

    private Map<String, Object> lastRow() {
        return jdbc.queryForMap("SELECT outcome, counted, called_llm, reason FROM ai_requests WHERE user_id = ?"
                + " ORDER BY id DESC LIMIT 1", user);
    }

    /** A counted AI draft for Monday; returns its body. */
    private JsonNode aiDraft(GenerateRequest request) throws Exception {
        llm.thenReply(replyFor(request));
        MvcResult result = generate(request).andExpect(status().isOk())
                .andExpect(jsonPath("$.mode").value("AI"))
                .andReturn();
        return json.readTree(result.getResponse().getContentAsString());
    }

    @Test
    void cancellingARunningGenerationStopsItAndDoesNotCount_US1_4_US5_4() throws Exception {
        GenerateRequest request = monday();
        llm.thenSleep(Duration.ofSeconds(30), replyFor(request));
        int calls = llm.requests().size();
        long begun = System.nanoTime();
        CompletableFuture<MvcResult> waiting = CompletableFuture.supplyAsync(() -> {
            try {
                return generate(request).andReturn();
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        });
        long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (llm.requests().size() == calls && System.nanoTime() < until) {
            Thread.sleep(20);
        }
        assertThat(llm.requests()).as("the LLM was asked").hasSize(calls + 1);

        cancel(request.requestId(), user).andExpect(status().isNoContent());

        MvcResult result = waiting.get(10, TimeUnit.SECONDS);
        assertThat(Duration.ofNanos(System.nanoTime() - begun)).isLessThan(Duration.ofSeconds(10));
        assertThat(result.getResponse().getStatus()).isEqualTo(409);
        assertThat(json.readTree(result.getResponse().getContentAsString()).path("code").asText())
                .isEqualTo("GENERATION_CANCELLED");
        assertThat(llm.wasCancelled()).isTrue();
        assertThat(lastRow()).containsEntry("outcome", "CANCELLED")
                .containsEntry("counted", false)
                .containsEntry("called_llm", true);
        assertThat(remaining()).isEqualTo(5);
    }

    @Test
    void anAiDraftNeverConfirmedIsGivenBackOnceWithinTenMinutes_edgeCaseClientLost() throws Exception {
        aiDraft(monday());
        GenerateRequest request = monday();
        aiDraft(request);
        assertThat(remaining()).isEqualTo(3);

        clock.set(start.plus(Duration.ofMinutes(9)));
        cancel(request.requestId(), user).andExpect(status().isNoContent());

        assertThat(lastRow()).containsEntry("outcome", "CANCELLED")
                .containsEntry("counted", false)
                .containsEntry("called_llm", true)
                .containsEntry("reason", "CLIENT_LOST");
        assertThat(remaining()).isEqualTo(4);

        cancel(request.requestId(), user).andExpect(status().isNoContent());
        assertThat(remaining()).as("given back once only").isEqualTo(4);
    }

    @Test
    void aConfirmedDraftStaysCounted() throws Exception {
        authSupport.createUserWithId(user);
        GenerateRequest request = monday();
        JsonNode draft = aiDraft(request);
        List<ConfirmRequest.Item> items = new ArrayList<>();
        for (JsonNode item : draft.path("items")) {
            items.add(new ConfirmRequest.Item(DayOfWeek.valueOf(item.path("day").asText()),
                    Meal.valueOf(item.path("meal").asText()), item.path("recipeId").asLong(), 2, ItemSource.AI));
        }
        mvc.perform(post("/api/v1/ai-planner/weeks/{weekStart}/confirm", nextWeek)
                        .header(HeaderCurrentUser.HEADER, user)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new ConfirmRequest(request.requestId(), items))))
                .andExpect(status().isOk());

        cancel(request.requestId(), user).andExpect(status().isNoContent());

        assertThat(lastRow()).containsEntry("outcome", "AI_DRAFT").containsEntry("counted", true);
        assertThat(remaining()).isEqualTo(4);
    }

    @Test
    void afterTenMinutesTheDraftStaysCounted() throws Exception {
        GenerateRequest request = monday();
        aiDraft(request);

        clock.set(start.plus(Duration.ofMinutes(11)));
        cancel(request.requestId(), user).andExpect(status().isNoContent());

        assertThat(lastRow()).containsEntry("outcome", "AI_DRAFT").containsEntry("counted", true);
        assertThat(remaining()).isEqualTo(4);
    }

    @Test
    void anotherUsersRequestIdChangesNothing() throws Exception {
        GenerateRequest request = monday();
        aiDraft(request);

        cancel(request.requestId(), user + 10_000).andExpect(status().isNoContent());

        assertThat(lastRow()).containsEntry("outcome", "AI_DRAFT").containsEntry("counted", true);
        assertThat(remaining()).isEqualTo(4);
        // still the owner's to give back
        cancel(request.requestId(), user).andExpect(status().isNoContent());
        assertThat(remaining()).isEqualTo(5);
    }

    @Test
    void anUnknownRequestIdIs204() throws Exception {
        cancel(UUID.randomUUID(), user).andExpect(status().isNoContent());
    }
}
