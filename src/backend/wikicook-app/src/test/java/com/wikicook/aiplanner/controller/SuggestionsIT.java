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
        // the second phở shares two main ingredients with Monday's; it comes after every other kind of Vietnamese
        assertThat(ids.indexOf(phoBoTai)).isGreaterThan(ids.indexOf(comTam)).isGreaterThan(ids.indexOf(banhMiTrung))
                .isGreaterThan(ids.indexOf(banhMiBo));
        assertThat(ids).as("only five: the second noodle dish does not fit").doesNotContain(bunBoHue);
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
        assertThat(ids.indexOf(phoBoTai)).as("same kind as the replaced phở").isEqualTo(ids.size() - 1);
    }

    @Test
    void excludedDraftDishesAreLeftOutAndMoreThan21IsRejected() throws Exception {
        List<Long> ids = ids(items(suggestions(DayOfWeek.TUESDAY, "exclude", comTam + "," + banhMiTrung)));
        assertThat(ids).doesNotContain(comTam, banhMiTrung);

        String tooMany = String.join(",", java.util.stream.LongStream.rangeClosed(1, 22).mapToObj(String::valueOf)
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
}
