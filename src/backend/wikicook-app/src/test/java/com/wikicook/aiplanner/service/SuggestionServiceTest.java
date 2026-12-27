package com.wikicook.aiplanner.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.ai.embedding.EmbeddingClient;
import com.wikicook.ai.llm.LlmClient;
import com.wikicook.ai.quota.AiQuotaService;
import com.wikicook.ai.testing.MutableClock;
import com.wikicook.aiplanner.config.AiPlannerProperties;
import com.wikicook.aiplanner.controller.SuggestionsUnavailableException;
import com.wikicook.aiplanner.domain.RankedRecipe;
import com.wikicook.aiplanner.domain.RecipeCard;
import com.wikicook.aiplanner.dto.GenerationConstraints;
import com.wikicook.aiplanner.dto.Suggestion;
import com.wikicook.aiplanner.dto.SuggestionList;
import com.wikicook.aiplanner.repository.EligibleRecipeQuery;
import com.wikicook.aiplanner.repository.RecipeCardQuery;
import com.wikicook.aiplanner.repository.RerankFeatureQuery;
import com.wikicook.aiplanner.repository.TasteProfileQuery;
import com.wikicook.common.diet.DietRestrictions;
import com.wikicook.mealplan.api.PlannedItem;
import com.wikicook.mealplan.domain.DietType;
import com.wikicook.mealplan.domain.Meal;
import com.wikicook.mealplan.port.PlannerProfile;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.LongStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * T084: "Gợi ý cho bạn" of one slot (US7, FR-033 – FR-041, research R15). Reads the database only: no LLM, no
 * embedding API, nothing written to {@code ai_requests}.
 */
class SuggestionServiceTest {

    private static final long USER = 7;
    private static final long VIET = 1;
    private static final LocalDate WEEK = LocalDate.of(2026, 11, 16);
    private static final UUID REQUEST = UUID.fromString("00000000-0000-0000-0000-000000000031");

    private final GenerationOptionsService options = mock(GenerationOptionsService.class);
    private final EligibleRecipeQuery eligibleQuery = mock(EligibleRecipeQuery.class);
    private final RerankFeatureQuery features = mock(RerankFeatureQuery.class);
    private final RecipeCardQuery cards = mock(RecipeCardQuery.class);
    private final TasteProfileQuery taste = mock(TasteProfileQuery.class);
    private final AiQuotaService quota = mock(AiQuotaService.class);
    private final EmbeddingClient embedding = mock(EmbeddingClient.class);
    private final LlmClient llm = mock(LlmClient.class);
    private final ObjectMapper json = new ObjectMapper();
    private final MutableClock clock = new MutableClock(Instant.parse("2026-11-12T03:00:00Z"));
    /** recipe id → category and main ingredients; by default each recipe its own */
    private final Map<Long, Long> categories = new HashMap<>();
    private final Map<Long, List<Long>> ingredients = new HashMap<>();
    private final Map<Long, String> cuisines = new HashMap<>();

    @BeforeEach
    void mocks() {
        when(embedding.model()).thenReturn("fake-embedding");
        when(taste.tasteVector(USER)).thenReturn(Optional.empty());
        when(options.profile(USER)).thenReturn(PlannerProfile.empty());
        when(options.plannedItems(USER, WEEK)).thenReturn(List.of());
        when(quota.constraintsOf(eq(USER), any())).thenReturn(Optional.empty());
        // breakfast 101 – 110
        when(eligibleQuery.eligibleByMeal(anySet(), any(), any())).thenAnswer(call -> {
            Map<Meal, List<Long>> byMeal = new EnumMap<>(Meal.class);
            byMeal.put(Meal.BREAKFAST, LongStream.rangeClosed(101, 110).boxed().toList());
            return byMeal;
        });
        when(features.features(anyCollection(), anyString())).thenAnswer(call -> {
            Map<Long, RankedRecipe> byId = new LinkedHashMap<>();
            call.<Collection<Long>>getArgument(0).forEach(id -> byId.put(id, ranked(id)));
            return byId;
        });
        when(features.pools(anyCollection(), anySet(), any(), anyString(), anyInt(), anyLong(), anySet()))
                .thenAnswer(call -> {
            List<RankedRecipe> pool = call.<Collection<Long>>getArgument(0).stream().sorted()
                    .limit(call.<Integer>getArgument(4)).map(this::ranked).toList();
            return Map.of(call.<Set<DayOfWeek>>getArgument(6).iterator().next(), pool);
        });
        when(cards.cards(anyCollection())).thenAnswer(call -> call.<Collection<Long>>getArgument(0).stream()
                .collect(Collectors.toMap(id -> id, id -> new RecipeCard(id, "Món " + id, "/img/" + id + ".jpg", 20,
                        DietType.NONE))));
    }

    private RankedRecipe ranked(long id) {
        List<Long> main = ingredients.getOrDefault(id, List.of(1000 + id));
        return new RankedRecipe(id, "Món " + id, VIET, cuisines.getOrDefault(id, "Việt Nam"),
                categories.getOrDefault(id, id), main, main.stream().map(i -> "nguyên liệu " + i).toList(), 20,
                4.0, 10, null);
    }

    private SuggestionService service(Duration timeout) {
        AiPlannerProperties properties = new AiPlannerProperties(new AiPlannerProperties.MealCutoffs(
                LocalTime.of(10, 0), LocalTime.of(14, 0), LocalTime.of(20, 0)));
        return new SuggestionService(options, eligibleQuery, features, cards, taste, new SlotReranker(properties),
                quota, embedding, json, properties, clock, timeout);
    }

    private SuggestionList suggest(Set<Long> exclude, UUID requestId, Long replacing) {
        return service(Duration.ofSeconds(2)).suggest(USER, WEEK, DayOfWeek.MONDAY, Meal.BREAKFAST, exclude,
                requestId, replacing);
    }

    private static List<Long> ids(SuggestionList list) {
        return list.items().stream().map(Suggestion::recipeId).toList();
    }

    @Test
    void atMostFiveOfTheSlotsMealWithCardAndReason_US7_1_US7_3() {
        SuggestionList list = suggest(Set.of(), null, null);

        assertThat(list.items()).hasSize(5);
        assertThat(ids(list)).allMatch(id -> id >= 101 && id <= 110);
        Suggestion first = list.items().getFirst();
        assertThat(first.title()).isEqualTo("Món " + first.recipeId());
        assertThat(first.coverImageUrl()).isEqualTo("/img/" + first.recipeId() + ".jpg");
        assertThat(first.totalTimeMinutes()).isEqualTo(20);
        assertThat(first.cuisineName()).isEqualTo("Việt Nam");
        assertThat(first.reason()).isEqualTo("Món sáng · Việt Nam · 20 phút");
        assertThat(first.sharedIngredientName()).isNull();
        assertThat(first.sharedWithDay()).isNull();
    }

    @Test
    void plannedExcludedAndReplacedRecipesAreNeverSuggested_US7_2() {
        when(options.plannedItems(USER, WEEK)).thenReturn(List.of(
                new PlannedItem(DayOfWeek.TUESDAY, Meal.BREAKFAST, 101L)));

        suggest(Set.of(102L, 103L), null, 104L);

        verify(features).pools(argThat(ids -> ids.size() == 6 && !ids.contains(101L) && !ids.contains(102L)
                && !ids.contains(103L) && !ids.contains(104L)), eq(Set.of()), eq(null), eq("fake-embedding"),
                eq(AiPlannerProperties.Suggestions.DEFAULTS.poolSize()), anyLong(), eq(Set.of(DayOfWeek.MONDAY)));
    }

    @Test
    void theOwnersRequestIdGivesTheConstraintsOfThatGeneration_US7_12_FR_040() throws Exception {
        GenerationConstraints draft = new GenerationConstraints(Set.of(5L), Set.of(6L), DietType.VEGETARIAN, 3, 30,
                Set.of(VIET));
        when(quota.constraintsOf(USER, REQUEST)).thenReturn(Optional.of(json.writeValueAsString(draft)));

        suggest(Set.of(), REQUEST, null);

        verify(eligibleQuery).eligibleByMeal(Set.of(Meal.BREAKFAST),
                new DietRestrictions(Set.of(5L), Set.of(6L), DietType.VEGETARIAN), 30);
        verify(features).pools(anyCollection(), eq(Set.of(VIET)), any(), anyString(), anyInt(), anyLong(), anySet());
        verify(options, never()).profile(USER);
    }

    @Test
    void withoutAGenerationOfTheUserTheSavedProfileIsUsed_FR_040() {
        // constraintsOf only finds the user's own rows, so another user's requestId gives nothing
        when(options.profile(USER)).thenReturn(new PlannerProfile(2, DietType.VEGAN, 45, Set.of(9L), Set.of(),
                Set.of(VIET)));

        suggest(Set.of(), REQUEST, null);

        verify(eligibleQuery).eligibleByMeal(Set.of(Meal.BREAKFAST),
                new DietRestrictions(Set.of(9L), Set.of(), DietType.VEGAN), 45);
        verify(features).pools(anyCollection(), eq(Set.of(VIET)), any(), anyString(), anyInt(), anyLong(), anySet());
    }

    @Test
    void unreadableStoredConstraintsFallBackToTheProfile() {
        when(quota.constraintsOf(USER, REQUEST)).thenReturn(Optional.of("{not json"));

        assertThat(suggest(Set.of(), REQUEST, null).items()).hasSize(5);
        verify(options).profile(USER);
    }

    @Test
    void theReplacedDishIsTheAvoidSoItsKindComesLast_FR_041() {
        // the planned dish of the slot (110) shares its category with 101 and 102
        categories.put(110L, 50L);
        categories.put(101L, 50L);
        categories.put(102L, 50L);
        when(options.plannedItems(USER, WEEK)).thenReturn(List.of(
                new PlannedItem(DayOfWeek.MONDAY, Meal.BREAKFAST, 110L)));

        SuggestionList list = suggest(Set.of(), null, 110L);

        assertThat(ids(list)).doesNotContain(101L, 102L).hasSize(5);
    }

    @Test
    void aSharedIngredientWithAnotherDishOfTheWeekIsNamedWithItsDay_FR_035() {
        // 101 shares ingredient 7 with Wednesday's planned 120; 105 shares ingredient 8 only with the replaced 110
        ingredients.put(120L, List.of(7L));
        ingredients.put(101L, List.of(7L));
        ingredients.put(110L, List.of(8L));
        ingredients.put(105L, List.of(8L));
        when(options.plannedItems(USER, WEEK)).thenReturn(List.of(
                new PlannedItem(DayOfWeek.WEDNESDAY, Meal.LUNCH, 120L),
                new PlannedItem(DayOfWeek.MONDAY, Meal.BREAKFAST, 110L)));

        SuggestionList list = suggest(Set.of(), null, 110L);

        Suggestion shared = list.items().stream().filter(s -> s.recipeId() == 101L).findFirst().orElseThrow();
        assertThat(shared.sharedIngredientName()).isEqualTo("nguyên liệu 7");
        assertThat(shared.sharedWithDay()).isEqualTo(DayOfWeek.WEDNESDAY);
        assertThat(shared.reason()).isEqualTo("Món sáng · Việt Nam · 20 phút · dùng chung nguyên liệu 7 với Thứ Tư");
        list.items().stream().filter(s -> s.recipeId() == 105L).findFirst().ifPresent(s -> {
            assertThat(s.sharedIngredientName()).isNull();
            assertThat(s.reason()).doesNotContain("dùng chung");
        });
    }

    @Test
    void theTasteVectorIsPassedToThePoolWhenThereIsOne_US7_13() {
        float[] vector = {1f, 0f};
        when(taste.tasteVector(USER)).thenReturn(Optional.of(vector));

        suggest(Set.of(), null, null);

        verify(features).pools(anyCollection(), anySet(), eq(vector), anyString(), anyInt(), anyLong(), anySet());
    }

    @Test
    void reasonLeavesOutWhatIsUnknown() {
        cuisines.put(101L, null);
        when(cards.cards(anyCollection())).thenAnswer(call -> call.<Collection<Long>>getArgument(0).stream()
                .collect(Collectors.toMap(id -> id, id -> new RecipeCard(id, "Món " + id, null, null,
                        DietType.NONE))));

        Suggestion first = suggest(Set.of(), null, null).items().stream().filter(s -> s.recipeId() == 101L)
                .findFirst().orElseThrow();

        assertThat(first.reason()).isEqualTo("Món sáng");
    }

    @Test
    void fewerEligibleGivesWhatThereIsAndNoneGivesAnEmptyList_US7_6() {
        when(eligibleQuery.eligibleByMeal(anySet(), any(), any())).thenReturn(
                new EnumMap<>(Map.of(Meal.BREAKFAST, List.of(101L, 102L))));
        assertThat(ids(suggest(Set.of(), null, null))).containsExactlyInAnyOrder(101L, 102L);

        when(eligibleQuery.eligibleByMeal(anySet(), any(), any())).thenReturn(
                new EnumMap<>(Map.of(Meal.BREAKFAST, List.of(101L))));
        assertThat(suggest(Set.of(101L), null, null).items()).isEmpty();
    }

    @Test
    void tooSlowOrFailingIsUnavailable_FR_038() {
        org.mockito.Mockito.doAnswer(call -> {
            Thread.sleep(2_000);
            return Map.of();
        }).when(features).pools(anyCollection(), anySet(), any(), anyString(), anyInt(), anyLong(), anySet());
        assertThatThrownBy(() -> service(Duration.ofMillis(100)).suggest(USER, WEEK, DayOfWeek.MONDAY,
                Meal.BREAKFAST, Set.of(), null, null)).isInstanceOf(SuggestionsUnavailableException.class);

        org.mockito.Mockito.doThrow(new org.springframework.dao.DataAccessResourceFailureException("db down"))
                .when(features).pools(anyCollection(), anySet(), any(), anyString(), anyInt(), anyLong(), anySet());
        assertThatThrownBy(() -> suggest(Set.of(), null, null))
                .isInstanceOf(SuggestionsUnavailableException.class);
    }

    @Test
    void noProviderCallAndNothingWrittenToAiRequests_FR_033_FR_036() {
        suggest(Set.of(), REQUEST, null);

        verifyNoInteractions(llm);
        verify(embedding, never()).embed(any(), any());
        verify(embedding, never()).embedBatch(anyList(), any());
        verify(quota, never()).reserve(any(), any(), any(), any(), any(), any(), any(), any());
        verify(quota, never()).reserve(any(), any(), any(), any(), any(), any(), any());
        verify(quota, never()).finish(anyLong(), any(), anyBoolean(), any(), any());
    }

    /** the seed {@code pools} got for this user, week and meal now */
    private long seedOf(long user, LocalDate week, Meal meal) {
        org.mockito.Mockito.clearInvocations(features);
        when(eligibleQuery.eligibleByMeal(anySet(), any(), any())).thenReturn(Map.of(meal, List.of(101L)));
        when(options.profile(anyLong())).thenReturn(PlannerProfile.empty());
        when(taste.tasteVector(anyLong())).thenReturn(Optional.empty());
        service(Duration.ofSeconds(2)).suggest(user, week, DayOfWeek.MONDAY, meal, Set.of(), null, null);
        org.mockito.ArgumentCaptor<Long> seed = org.mockito.ArgumentCaptor.forClass(Long.class);
        verify(features).pools(anyCollection(), anySet(), any(), anyString(), anyInt(), seed.capture(), anySet());
        return seed.getValue();
    }

    @Test
    void theListIsKeptAllDayAndChangesWithTheUserTheWeekTheMealAndTheNextDay_FR_034a() {
        long now = seedOf(USER, WEEK, Meal.BREAKFAST);

        clock.set(Instant.parse("2026-11-12T16:59:00Z")); // 23:59 the same day in Vietnam
        assertThat(seedOf(USER, WEEK, Meal.BREAKFAST)).isEqualTo(now);
        assertThat(Set.of(now, seedOf(USER + 1, WEEK, Meal.BREAKFAST), seedOf(USER, WEEK.plusWeeks(1), Meal.BREAKFAST),
                seedOf(USER, WEEK, Meal.LUNCH))).hasSize(4);
        clock.set(Instant.parse("2026-11-12T17:00:00Z")); // midnight
        assertThat(seedOf(USER, WEEK, Meal.BREAKFAST)).isNotEqualTo(now);
    }
}
