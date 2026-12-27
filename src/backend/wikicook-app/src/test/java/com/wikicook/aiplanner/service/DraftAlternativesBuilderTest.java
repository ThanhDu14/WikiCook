package com.wikicook.aiplanner.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wikicook.ai.embedding.EmbeddingClient;
import com.wikicook.aiplanner.config.AiPlannerProperties;
import com.wikicook.aiplanner.domain.RankedRecipe;
import com.wikicook.aiplanner.domain.RecipeCard;
import com.wikicook.aiplanner.dto.AlternativeOption;
import com.wikicook.aiplanner.dto.SlotAlternatives;
import com.wikicook.aiplanner.repository.RecipeCardQuery;
import com.wikicook.aiplanner.repository.RerankFeatureQuery;
import com.wikicook.aiplanner.repository.TasteProfileQuery;
import com.wikicook.mealplan.api.PlannedItem;
import com.wikicook.mealplan.domain.DietType;
import com.wikicook.mealplan.domain.Meal;
import com.wikicook.mealplan.domain.SlotKey;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * T084b: ranked alternatives for every meal of a draft (FR-039, US7-10/12/14), from a wide pool of the meal's
 * recipes eligible in the same generation (so within its constraints), without any provider call (research R15).
 */
class DraftAlternativesBuilderTest {

    private static final long USER = 7;
    private static final long VIET = 1;
    private static final long SEED = 31;
    private static final SlotKey MON_BREAKFAST = new SlotKey(DayOfWeek.MONDAY, Meal.BREAKFAST);
    private static final SlotKey MON_LUNCH = new SlotKey(DayOfWeek.MONDAY, Meal.LUNCH);
    private static final SlotKey TUE_BREAKFAST = new SlotKey(DayOfWeek.TUESDAY, Meal.BREAKFAST);

    private final RerankFeatureQuery features = mock(RerankFeatureQuery.class);
    private final RecipeCardQuery cards = mock(RecipeCardQuery.class);
    private final TasteProfileQuery taste = mock(TasteProfileQuery.class);
    private final EmbeddingClient embedding = mock(EmbeddingClient.class);
    /** recipe id → category; ids 1xx breakfast, 2xx lunch */
    private final Map<Long, Long> categories = new HashMap<>();

    @BeforeEach
    void mocks() {
        when(embedding.model()).thenReturn("fake-embedding");
        when(taste.tasteVector(USER)).thenReturn(Optional.empty());
        when(features.features(anyCollection(), anyString())).thenAnswer(call -> {
            Map<Long, RankedRecipe> byId = new LinkedHashMap<>();
            for (Long id : call.<Collection<Long>>getArgument(0)) {
                byId.put(id, ranked(id));
            }
            return byId;
        });
        when(features.pools(anyCollection(), anySet(), any(), anyString(), anyInt(), anyLong(), anySet()))
                .thenAnswer(call -> {
            List<RankedRecipe> pool = call.<Collection<Long>>getArgument(0).stream()
                    .limit(call.<Integer>getArgument(4)).map(this::ranked).toList();
            return call.<Set<DayOfWeek>>getArgument(6).stream().collect(Collectors.toMap(day -> day, day -> pool));
        });
        when(cards.cards(anyCollection())).thenAnswer(call -> call.<Collection<Long>>getArgument(0).stream()
                .collect(Collectors.toMap(id -> id, id -> new RecipeCard(id, "Món " + id, "/img/" + id + ".jpg", 20,
                        DietType.NONE))));
    }

    private DraftAlternativesBuilder builder(int perSlot) {
        AiPlannerProperties.Suggestions s = AiPlannerProperties.Suggestions.DEFAULTS;
        AiPlannerProperties properties = new AiPlannerProperties(new AiPlannerProperties.MealCutoffs(
                LocalTime.of(10, 0), LocalTime.of(14, 0), LocalTime.of(20, 0)),
                new AiPlannerProperties.Suggestions(s.poolSize(), perSlot, s.tasteHistory(), s.weights(),
                        s.ratingPriorMean(), s.ratingPriorWeight()));
        return new DraftAlternativesBuilder(new SlotReranker(properties), features, cards, taste, embedding,
                properties);
    }

    /** Distinct ingredients per recipe, so only categories make dishes alike. */
    private RankedRecipe ranked(long id) {
        return new RankedRecipe(id, "Món " + id, VIET, "Việt Nam", categories.getOrDefault(id, id),
                List.of(1000 + id), List.of("nguyên liệu " + id), 20, 4.0, 10, null);
    }

    /** Eligible recipes of the generation: breakfast 101 – 110, lunch 201 – 210. */
    private static Map<Meal, List<Long>> eligible() {
        Map<Meal, List<Long>> byMeal = new EnumMap<>(Meal.class);
        for (Meal meal : List.of(Meal.BREAKFAST, Meal.LUNCH)) {
            long base = meal == Meal.BREAKFAST ? 100 : 200;
            byMeal.put(meal, java.util.stream.LongStream.rangeClosed(base + 1, base + 10).boxed().toList());
        }
        return byMeal;
    }

    private static List<Long> ids(SlotAlternatives alternatives) {
        return alternatives.options().stream().map(AlternativeOption::recipeId).toList();
    }

    private static SlotAlternatives of(List<SlotAlternatives> all, SlotKey slot) {
        return all.stream().filter(a -> a.day() == slot.day() && a.meal() == slot.meal()).findFirst().orElseThrow();
    }

    @Test
    void everyFilledAndChooseSlotGetsAlternativesOfItsMealNotInTheDraftNorPlanned_FR_039() {
        Map<SlotKey, Long> picks = new LinkedHashMap<>();
        picks.put(MON_BREAKFAST, 101L);
        picks.put(MON_LUNCH, 201L);
        List<PlannedItem> planned = List.of(new PlannedItem(DayOfWeek.WEDNESDAY, Meal.BREAKFAST, 102L));

        List<SlotAlternatives> all = builder(5).build(USER, picks, List.of(TUE_BREAKFAST), eligible(), planned,
                Set.of(), SEED);

        assertThat(all).extracting(SlotAlternatives::day, SlotAlternatives::meal).containsExactly(
                org.assertj.core.groups.Tuple.tuple(DayOfWeek.MONDAY, Meal.BREAKFAST),
                org.assertj.core.groups.Tuple.tuple(DayOfWeek.MONDAY, Meal.LUNCH),
                org.assertj.core.groups.Tuple.tuple(DayOfWeek.TUESDAY, Meal.BREAKFAST));
        for (SlotAlternatives a : all) {
            assertThat(a.options()).hasSize(5);
            assertThat(ids(a)).doesNotContain(101L, 201L, 102L);
            long base = a.meal() == Meal.BREAKFAST ? 100 : 200;
            assertThat(ids(a)).allMatch(id -> id > base && id <= base + 10);
        }
        AlternativeOption first = of(all, MON_BREAKFAST).options().getFirst();
        assertThat(first.recipeName()).isEqualTo("Món " + first.recipeId());
        assertThat(first.coverImageUrl()).isEqualTo("/img/" + first.recipeId() + ".jpg");
        assertThat(first.cuisineName()).isEqualTo("Việt Nam");
        assertThat(first.dietType()).isEqualTo(DietType.NONE);
    }

    @Test
    void theDishInTheSlotIsAvoidedSoItsKindComesLast_US7_14() {
        // 101 (in the slot) shares its category with 103 and 104
        categories.put(101L, 50L);
        categories.put(103L, 50L);
        categories.put(104L, 50L);
        Map<SlotKey, Long> picks = Map.of(MON_BREAKFAST, 101L);

        SlotAlternatives monday = of(builder(10).build(USER, picks, List.of(), eligible(), List.of(), Set.of(), SEED),
                MON_BREAKFAST);

        assertThat(ids(monday)).endsWith(103L, 104L).hasSize(9);
    }

    @Test
    void perSlotLimitComesFromTheSettings() {
        List<SlotAlternatives> all = builder(3).build(USER, Map.of(MON_BREAKFAST, 101L), List.of(), eligible(),
                List.of(), Set.of(), SEED);

        assertThat(of(all, MON_BREAKFAST).options()).hasSize(3);
    }

    @Test
    void onePoolPerMealFromTheEligibleRecipesWithoutTheTakenOnes() {
        Map<SlotKey, Long> picks = new LinkedHashMap<>();
        picks.put(MON_BREAKFAST, 101L);
        picks.put(TUE_BREAKFAST, 102L);

        builder(5).build(USER, picks, List.of(), eligible(), List.of(), Set.of(1L), SEED);

        verify(features, times(1)).pools(
                org.mockito.ArgumentMatchers.argThat(ids -> !ids.contains(101L) && !ids.contains(102L)
                        && ids.contains(103L) && ids.size() == 8),
                eq(Set.of(1L)), eq(null), eq("fake-embedding"),
                eq(AiPlannerProperties.Suggestions.DEFAULTS.poolSize()), eq(SEED),
                eq(Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY)));
    }

    @Test
    void oneTasteVectorForTheWholeDraftAndNoProviderCall() {
        Map<SlotKey, Long> picks = new LinkedHashMap<>();
        picks.put(MON_BREAKFAST, 101L);
        picks.put(MON_LUNCH, 201L);
        picks.put(TUE_BREAKFAST, 102L);

        builder(5).build(USER, picks, List.of(), eligible(), List.of(), Set.of(), SEED);

        verify(taste, times(1)).tasteVector(USER);
        verify(features, times(1)).features(anyCollection(), anyString());
        verify(features, times(2)).pools(anyCollection(), anySet(), any(), anyString(), anyInt(), eq(SEED), anySet());
        verify(cards, times(1)).cards(anyCollection());
        verify(embedding, never()).embed(any(), any());
        verify(embedding, never()).embedBatch(anyList(), any());
    }

    @Test
    void noCandidatesLeftGivesAnEmptyListForThatSlot_US7_6() {
        Map<Meal, List<Long>> onlyOne = new EnumMap<>(Meal.class);
        onlyOne.put(Meal.BREAKFAST, List.of(101L));

        List<SlotAlternatives> all = builder(5).build(USER, Map.of(MON_BREAKFAST, 101L), List.of(), onlyOne,
                List.of(), Set.of(), SEED);

        assertThat(of(all, MON_BREAKFAST).options()).isEmpty();
    }
}
