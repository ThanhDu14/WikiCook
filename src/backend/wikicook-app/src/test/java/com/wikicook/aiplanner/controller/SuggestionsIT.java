package com.wikicook.aiplanner.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.ai.quota.AiFeature;
import com.wikicook.ai.quota.AiOutcome;
import com.wikicook.ai.quota.AiQuotaService;
import com.wikicook.ai.quota.AiTrigger;
import com.wikicook.ai.testing.FakeEmbeddingClient;
import com.wikicook.ai.testing.FakeLlmClient;
import com.wikicook.aiplanner.dto.GenerationConstraints;
import com.wikicook.aiplanner.repository.TasteProfileQuery;
import com.wikicook.aiplanner.support.RecipeEmbeddingFixtures;
import com.wikicook.aiplanner.support.RecipeFixtures;
import com.wikicook.mealplan.api.DraftItem;
import com.wikicook.mealplan.api.MealPlanWriteFacade;
import com.wikicook.mealplan.domain.DietType;
import com.wikicook.mealplan.domain.ItemSource;
import com.wikicook.mealplan.domain.Meal;
import com.wikicook.mealplan.port.DietaryProfilePort;
import com.wikicook.mealplan.port.PlannerProfile;
import com.wikicook.mealplan.service.WeekCalendar;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import com.wikicook.support.HeaderCurrentUser;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * T085: "Gợi ý cho bạn" end to end (US7, FR-033 – FR-041, research R15). Vectors are written by hand
 * ({@link RecipeEmbeddingFixtures}) and the taste vector comes from a test {@link TasteProfileQuery} (research R17),
 * so nothing here calls a provider.
 */
@SpringBootTest(properties = "wikicook.ai.mode=mock")
@AutoConfigureMockMvc
@Import({HeaderCurrentUser.class, AuthTestSupport.class})
class SuggestionsIT extends AbstractPostgresIT {

    private static final AtomicLong NEXT_USER = new AtomicLong(4300);
    private static final int DIMENSIONS = 768;

    /** The profile and the taste of every user of this test; reset before each test. */
    static final class Settings {
        volatile PlannerProfile profile = PlannerProfile.empty();
        volatile float[] taste;
        volatile long tasteDelayMillis;
    }

    @TestConfiguration
    static class Beans {

        @Bean
        Settings settings() {
            return new Settings();
        }

        @Bean
        @Primary
        FakeLlmClient fakeLlmClient() {
            return new FakeLlmClient();
        }

        @Bean
        @Primary
        FakeEmbeddingClient fakeEmbeddingClient() {
            return new FakeEmbeddingClient(DIMENSIONS);
        }

        @Bean
        @Primary
        DietaryProfilePort testProfile(Settings settings) {
            return userId -> settings.profile;
        }

        /** The mean of the "saved" dishes is fixed by the test; a delay stands for a slow database. */
        @Bean
        @Primary
        TasteProfileQuery testTaste(Settings settings) {
            return userId -> {
                if (settings.tasteDelayMillis > 0) {
                    try {
                        Thread.sleep(settings.tasteDelayMillis);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                return Optional.ofNullable(settings.taste);
            };
        }
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    AuthTestSupport authSupport;

    @Autowired
    ObjectMapper json;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    NamedParameterJdbcTemplate named;

    @Autowired
    Settings settings;

    @Autowired
    FakeLlmClient llm;

    @Autowired
    FakeEmbeddingClient embedding;

    @Autowired
    MealPlanWriteFacade mealPlans;


    @Autowired
    AiQuotaService quota;

    private final LocalDate nextWeek = WeekCalendar.currentWeekStart(Clock.systemUTC()).plusWeeks(1);
    private long user;
    private long viet;
    private long phoBo;
    private long phoBoTai;
    private long bunBoHue;
    private long comTam;
    private long banhMiTrung;
    private long banhMiBo;
    private long sushi;
    private String beefName;

    @BeforeEach
    void seed() {
        settings.profile = PlannerProfile.empty();
        settings.taste = null;
        settings.tasteDelayMillis = 0;
        user = NEXT_USER.incrementAndGet();
        authSupport.createUserWithId(user); // StubCurrentUser used to create the row on every request

        RecipeFixtures.clear(jdbc);
        RecipeFixtures f = new RecipeFixtures(jdbc);
        viet = f.cuisine("Việt Nam");
        long japan = f.cuisine("Nhật Bản");
        long noodle = f.category("Món nước gợi ý");
        long rice = f.category("Cơm gợi ý");
        long bread = f.category("Bánh mì gợi ý");
        long japanese = f.category("Món Nhật gợi ý");
        // names unique to this test: ingredients outlive RecipeFixtures.clear
        beefName = "thịt bò gợi ý";
        long beef = f.ingredient(beefName, "MEAT");
        long noodles = f.ingredient("bánh phở gợi ý", "PLANT");
        long pork = f.ingredient("sườn heo gợi ý", "MEAT");
        long loaf = f.ingredient("ổ bánh mì gợi ý", "PLANT");
        long egg = f.ingredient("trứng gà gợi ý", "OTHER");
        long salmon = f.ingredient("cá hồi gợi ý", "SEAFOOD");

        phoBo = breakfast(f, "Phở bò Monday").cuisine(viet).category(noodle).ingredients(beef, noodles).create();
        phoBoTai = breakfast(f, "Phở bò tái").cuisine(viet).category(noodle).ingredients(beef, noodles).create();
        bunBoHue = breakfast(f, "Bún bò Huế").cuisine(viet).category(noodle).ingredients(beef).create();
        comTam = breakfast(f, "Cơm tấm sườn").cuisine(viet).category(rice).ingredients(pork).create();
        banhMiTrung = breakfast(f, "Bánh mì trứng").cuisine(viet).category(bread).minutes(5, 10)
                .ingredients(loaf, egg).create();
        banhMiBo = breakfast(f, "Bánh mì bò").cuisine(viet).category(bread).ingredients(loaf, beef).create();
        sushi = breakfast(f, "Sushi cá hồi").cuisine(japan).category(japanese).ingredients(salmon).create();
        f.newRecipe("Cơm gà trưa").cuisine(viet).category(rice).ingredients(pork).create(); // lunch only

        // Phở bò is Monday's breakfast
        mealPlans.saveDraft(user, nextWeek, List.of(
                new DraftItem(DayOfWeek.MONDAY, Meal.BREAKFAST, phoBo, 2, ItemSource.MANUAL)));
    }

    private static RecipeFixtures.Builder breakfast(RecipeFixtures f, String title) {
        return f.newRecipe(title).meals(true, false, false);
    }

    private ResultActions suggestions(DayOfWeek day, String... params) throws Exception {
        var request = get("/api/v1/ai-planner/weeks/{weekStart}/suggestions", nextWeek)
                .header(HeaderCurrentUser.HEADER, user)
                .param("day", day.name())
                .param("meal", "BREAKFAST");
        for (int i = 0; i < params.length; i += 2) {
            request.param(params[i], params[i + 1]);
        }
        return mvc.perform(request);
    }

    private JsonNode items(ResultActions result) throws Exception {
        return json.readTree(result.andExpect(status().isOk()).andReturn().getResponse().getContentAsString())
                .path("items");
    }

    private static List<Long> ids(JsonNode items) {
        List<Long> ids = new ArrayList<>();
        items.forEach(item -> ids.add(item.path("recipeId").asLong()));
        return ids;
    }

    @Test
    void preferredCuisineFirstNearDuplicatesAfterAndTheSharedIngredientNamed_US7_3_US7_8_FR_034_FR_035()
            throws Exception {
        settings.profile = new PlannerProfile(2, DietType.NONE, null, Set.of(), Set.of(), Set.of(viet));

        JsonNode items = items(suggestions(DayOfWeek.TUESDAY));

        List<Long> ids = ids(items);
        assertThat(ids).hasSize(5).doesNotContain(phoBo);
        assertThat(ids.getLast()).as("Japanese after every Vietnamese dish").isEqualTo(sushi);
        // both noodle soups are the kind of Monday's phở: only five, so one of them fits, after every other Vietnamese
        assertThat(ids.get(3)).isIn(phoBoTai, bunBoHue);
        assertThat(ids.subList(0, 3)).containsExactlyInAnyOrder(comTam, banhMiTrung, banhMiBo);
        for (JsonNode item : items) {
            assertThat(item.path("title").asText()).isNotBlank();
            assertThat(item.has("coverImageUrl")).isTrue();
            assertThat(item.path("reason").asText()).startsWith("Món sáng · ");
        }
        JsonNode beefBread = items.get(ids.indexOf(banhMiBo));
        assertThat(beefBread.path("sharedIngredientName").asText()).isEqualTo(beefName);
        assertThat(beefBread.path("sharedWithDay").asText()).isEqualTo("MONDAY");
        assertThat(beefBread.path("reason").asText()).endsWith("· dùng chung " + beefName + " với Thứ Hai");
        assertThat(items.get(ids.indexOf(comTam)).path("sharedIngredientName").isNull()).isTrue();
    }

    @Test
    void aDishNearTheSavedOnesComesFirstInItsTier_US7_13() throws Exception {
        RecipeEmbeddingFixtures vectors = new RecipeEmbeddingFixtures(named);
        vectors.vector(comTam, embedding.model(), DIMENSIONS, 0, 1);
        vectors.vector(banhMiTrung, embedding.model(), DIMENSIONS, 1, 0);
        vectors.vector(banhMiBo, embedding.model(), DIMENSIONS, 0, 1);
        float[] taste = new float[DIMENSIONS];
        taste[0] = 1;
        settings.taste = taste;

        assertThat(ids(items(suggestions(DayOfWeek.THURSDAY))).getFirst()).isEqualTo(banhMiTrung);
    }

    @Test
    void theOpenDraftsConstraintsApplyForItsOwnerOnly_US7_12_FR_040() throws Exception {
        UUID requestId = UUID.randomUUID();
        GenerationConstraints quick = new GenerationConstraints(Set.of(), Set.of(), DietType.NONE, 2, 20, Set.of());
        long row = quota.reserve(AiFeature.MEAL_PLANNER, AiTrigger.USER, user, null, nextWeek, 3, quick, requestId)
                .requestRowId();
        quota.finish(row, AiOutcome.AI_DRAFT, true, 0, null);

        JsonNode mine = items(suggestions(DayOfWeek.TUESDAY, "requestId", requestId.toString()));
        assertThat(ids(mine)).containsExactly(banhMiTrung);
        mine.forEach(item -> assertThat(item.path("totalTimeMinutes").asInt()).isLessThanOrEqualTo(20));

        long other = NEXT_USER.incrementAndGet();
        authSupport.createUserWithId(other);
        JsonNode theirs = items(mvc.perform(get("/api/v1/ai-planner/weeks/{weekStart}/suggestions", nextWeek)
                .header(HeaderCurrentUser.HEADER, other)
                .param("day", "TUESDAY").param("meal", "BREAKFAST").param("requestId", requestId.toString())));
        assertThat(theirs.size()).as("someone else's requestId gives their own profile").isGreaterThan(1);
    }

    @Test
    void theReplacedDishsKindComesLast_US7_14_FR_041() throws Exception {
        List<Long> ids = ids(items(suggestions(DayOfWeek.MONDAY, "replacing", String.valueOf(phoBo))));

        assertThat(ids).doesNotContain(phoBo);
        // either of the two noodle soups, whichever has its turn, but only after every other kind
        assertThat(ids.getLast()).as("same kind as the replaced phở").isIn(phoBoTai, bunBoHue);
        assertThat(ids.subList(0, ids.size() - 1)).doesNotContain(phoBoTai, bunBoHue);
    }

    @Test
    void excludedDraftDishesAreLeftOutAndMoreThan84IsRejected() throws Exception {
        List<Long> ids = ids(items(suggestions(DayOfWeek.TUESDAY, "exclude", comTam + "," + banhMiTrung)));
        assertThat(ids).doesNotContain(comTam, banhMiTrung);

        String tooMany = String.join(",", java.util.stream.LongStream.rangeClosed(1, 85).mapToObj(String::valueOf)
                .toList());
        suggestions(DayOfWeek.TUESDAY, "exclude", tooMany)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void stillSuggestedWithTheHourlyAllowanceUsedUpAndNothingRecorded_US7_5_FR_036() throws Exception {
        for (int i = 0; i < AiQuotaService.HOURLY_LIMIT; i++) {
            long row = quota.reserve(AiFeature.MEAL_PLANNER, AiTrigger.USER, user, null, nextWeek, 1, null).requestRowId();
            quota.finish(row, AiOutcome.AI_DRAFT, true, 0, null);
        }
        int rows = jdbc.queryForObject("SELECT count(*) FROM ai_requests WHERE user_id = ?", Integer.class, user);
        int llmCalls = llm.requests().size();

        assertThat(items(suggestions(DayOfWeek.TUESDAY)).size()).isPositive();

        assertThat(jdbc.queryForObject("SELECT count(*) FROM ai_requests WHERE user_id = ?", Integer.class, user))
                .isEqualTo(rows);
        assertThat(llm.requests()).hasSize(llmCalls);
    }

    @Test
    void slowerThanTwoAndAHalfSecondsIs503_US7_7_FR_038() throws Exception {
        settings.tasteDelayMillis = 3_500;

        suggestions(DayOfWeek.TUESDAY)
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("SUGGESTIONS_UNAVAILABLE"));
    }

    /** 210 unrated breakfasts in three categories, each with its own main ingredient; the catalogue of seed() goes. */
    private List<Long> manyBreakfasts() {
        RecipeFixtures.clear(jdbc);
        RecipeFixtures f = new RecipeFixtures(jdbc);
        long[] kinds = {f.category("Món nước gợi ý"), f.category("Cơm gợi ý"), f.category("Bánh mì gợi ý")};
        List<Long> ids = new ArrayList<>();
        for (int i = 0; i < 210; i++) {
            ids.add(breakfast(f, "Món sáng số " + i).cuisine(viet).category(kinds[i % 3])
                    .ingredients(f.ingredient("nguyên liệu gợi ý " + i, "PLANT")).create());
        }
        return ids;
    }

    private Set<Long> weekOfSuggestions() throws Exception {
        Set<Long> all = new java.util.HashSet<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            all.addAll(ids(items(suggestions(day))));
        }
        return all;
    }

    @Test
    void sevenDaysShareNoSuggestionAndTheSameSlotStaysTheSame_FR_034a() throws Exception {
        manyBreakfasts();

        assertThat(weekOfSuggestions()).as("5 dishes for each of 7 days").hasSize(35);
        assertThat(ids(items(suggestions(DayOfWeek.FRIDAY)))).isEqualTo(ids(items(suggestions(DayOfWeek.FRIDAY))));
    }

    @Test
    void anotherUserGetsOtherSuggestions_FR_034a() throws Exception {
        manyBreakfasts();
        List<Long> mine = ids(items(suggestions(DayOfWeek.TUESDAY)));
        user = NEXT_USER.incrementAndGet();
        authSupport.createUserWithId(user);

        assertThat(ids(items(suggestions(DayOfWeek.TUESDAY)))).hasSize(5).isNotEqualTo(mine);
    }

    @Test
    void planningADishKeepsTheOtherSuggestionsOfTheDay_FR_034a() throws Exception {
        manyBreakfasts();
        List<Long> before = ids(items(suggestions(DayOfWeek.TUESDAY)));

        List<Long> after = ids(items(suggestions(DayOfWeek.TUESDAY, "exclude", String.valueOf(before.getFirst()))));

        assertThat(after).hasSize(5).containsAll(before.subList(1, 5));
    }

    @Test
    void aClearlyBetterRatedDishIsSuggestedFirstEveryDay_FR_034a() throws Exception {
        long best = manyBreakfasts().get(200);
        jdbc.update("UPDATE recipes SET rating_avg = 4.8, review_count = 50 WHERE id = ?", best);

        for (DayOfWeek day : DayOfWeek.values()) {
            assertThat(ids(items(suggestions(day))).getFirst()).as("%s", day).isEqualTo(best);
        }
    }

    /** alternatives of a backup draft for the free breakfasts of the week, by day */
    private List<List<Long>> draftAlternatives() throws Exception {
        llm.thenFail();
        String body = json.writeValueAsString(new com.wikicook.aiplanner.dto.GenerateRequest(UUID.randomUUID(),
                java.util.EnumSet.allOf(DayOfWeek.class), Set.of(Meal.BREAKFAST),
                new GenerationConstraints(Set.of(), Set.of(), DietType.NONE, 2, null, Set.of())));
        JsonNode draft = json.readTree(mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .post("/api/v1/ai-planner/weeks/{weekStart}/generations", nextWeek)
                        .header(HeaderCurrentUser.HEADER, user)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        List<List<Long>> days = new ArrayList<>();
        draft.path("alternatives").forEach(slot -> days.add(ids(slot.path("options"))));
        return days;
    }

    @Test
    void swapsDifferBetweenDaysAndBetweenDrafts_FR_039() throws Exception {
        manyBreakfasts();

        List<List<Long>> first = draftAlternatives();
        List<List<Long>> second = draftAlternatives();

        // Monday's breakfast is already planned
        assertThat(first).hasSize(6).allSatisfy(options -> assertThat(options).hasSize(5));
        assertThat(first.stream().flatMap(List::stream).distinct().count()).isEqualTo(30);
        assertThat(second).isNotEqualTo(first);
    }
}
