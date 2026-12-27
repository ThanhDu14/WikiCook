package com.wikicook.aiplanner.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.aiplanner.domain.Candidate;
import com.wikicook.mealplan.domain.Meal;
import com.wikicook.mealplan.domain.SlotKey;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/** Research R7a: whatever was picked, a week repeats a kind of dish as little as its candidates allow. */
class WeekVarietyTest {

    private static final long VIET = 1;
    private static final long JAPAN = 2;

    private static Candidate dish(long id, long category, long mainIngredient, long cuisine) {
        return new Candidate(id, "Món " + id, Set.of(Meal.BREAKFAST), 20, cuisine, "c" + cuisine, category,
                List.of(mainIngredient), List.of("n" + mainIngredient), (int) id);
    }

    private static Candidate dish(long id, long category) {
        return dish(id, category, 1000 + id, VIET);
    }

    /** {@code perCategory[i]} dishes of category i, ids from 0. */
    private static List<Candidate> list(int... perCategory) {
        List<Candidate> list = new ArrayList<>();
        for (int category = 0; category < perCategory.length; category++) {
            for (int i = 0; i < perCategory[category]; i++) {
                list.add(dish(list.size(), category));
            }
        }
        return list;
    }

    private static Map<SlotKey, Long> breakfasts(long... ids) {
        Map<SlotKey, Long> picks = new TreeMap<>();
        for (int i = 0; i < ids.length; i++) {
            picks.put(new SlotKey(DayOfWeek.of(i + 1), Meal.BREAKFAST), ids[i]);
        }
        return picks;
    }

    private static Map<SlotKey, Long> improve(Map<SlotKey, Long> picks, List<Candidate> breakfast) {
        return WeekVariety.improve(picks, Map.of(Meal.BREAKFAST, breakfast), Set.of(), 1L);
    }

    /** At most {@code max} dishes of a category, none on two days running, no dish twice, all from the list. */
    static void assertBalanced(Map<SlotKey, Long> picks, List<Candidate> list, int max) {
        Map<Long, Candidate> byId = list.stream().collect(Collectors.toMap(Candidate::recipeId, Function.identity()));
        assertThat(byId.keySet()).containsAll(picks.values());
        assertThat(new HashSet<>(picks.values())).hasSameSizeAs(picks.values());
        List<Long> categories = new TreeMap<>(picks).values().stream().map(id -> byId.get(id).categoryId()).toList();
        assertThat(categories).allSatisfy(c -> assertThat(Collections.frequency(categories, c)).isLessThanOrEqualTo(max));
        for (int i = 1; i < categories.size(); i++) {
            assertThat(categories.get(i)).as("days %d and %d of %s", i, i + 1, categories)
                    .isNotEqualTo(categories.get(i - 1));
        }
    }

    @Test
    void aWeekOfOneKindIsSpreadOverEveryKind() {
        List<Candidate> three = list(7, 7, 7);
        List<Candidate> nine = list(7, 1, 1, 1, 1, 1, 1, 1, 1);

        assertBalanced(improve(breakfasts(0, 1, 2, 3, 4, 5, 6), three), three, 3);
        assertBalanced(improve(breakfasts(0, 1, 2, 3, 4, 5, 6), nine), nine, 1);
    }

    @Test
    void anyAnswerEndsAtTheFewestRepeatsPossible() {
        Random random = new Random(7);
        for (int run = 0; run < 300; run++) {
            int kinds = 2 + random.nextInt(9);
            int[] sizes = new int[kinds];
            java.util.Arrays.fill(sizes, 5);
            List<Candidate> list = list(sizes);
            List<Candidate> shuffled = new ArrayList<>(list);
            Collections.shuffle(shuffled, random);
            Map<SlotKey, Long> picks = breakfasts(shuffled.stream().limit(7).mapToLong(Candidate::recipeId).toArray());

            assertBalanced(improve(picks, list), list, (6 + kinds) / kinds); // ceil(7 / kinds)
        }
    }

    @Test
    void aVariedWeekIsLeftAlone() {
        List<Candidate> list = list(3, 3, 3, 3, 3, 3, 3);
        Map<SlotKey, Long> picks = breakfasts(0, 3, 6, 9, 12, 15, 18);

        assertThat(improve(picks, list)).isEqualTo(picks);
    }

    @Test
    void movingADishIsPreferredToReplacingIt() {
        List<Candidate> list = list(4, 4, 4);

        Map<SlotKey, Long> result = improve(breakfasts(0, 1, 4, 5, 8), list);

        assertThat(result.values()).containsExactlyInAnyOrder(0L, 1L, 4L, 5L, 8L);
        assertBalanced(result, list, 2);
    }

    @Test
    void onlyOneKindKeepsEverySlotFilled() {
        List<Candidate> list = list(9);
        Map<SlotKey, Long> picks = breakfasts(0, 1, 2, 3, 4, 5, 6);

        Map<SlotKey, Long> result = improve(picks, list);

        assertThat(result).containsOnlyKeys(picks.keySet());
        assertThat(new HashSet<>(result.values())).hasSize(7);
    }

    @Test
    void noSpareDishesOrNoPicksIsFine() {
        Map<SlotKey, Long> picks = breakfasts(0, 1, 2);

        assertThat(improve(picks, list(3)).values()).containsExactlyInAnyOrder(0L, 1L, 2L);
        assertThat(improve(Map.of(), list(3))).isEmpty();
    }

    @Test
    void theSameMainIngredientIsAvoidedWhenPossible() {
        List<Candidate> list = List.of(dish(0, 0, 50, VIET), dish(1, 1, 50, VIET), dish(2, 1, 60, VIET));

        assertThat(improve(breakfasts(0, 1), list).values()).containsExactlyInAnyOrder(0L, 2L);
    }

    @Test
    void aPreferredDishIsOnlyReplacedByAPreferredOne() {
        List<Candidate> list = List.of(dish(0, 0, 50, JAPAN), dish(1, 0, 51, JAPAN), dish(2, 1, 52, VIET));

        assertThat(WeekVariety.improve(breakfasts(0, 1), Map.of(Meal.BREAKFAST, list), Set.of(JAPAN), 1L).values())
                .containsExactlyInAnyOrder(0L, 1L);
    }

    @Test
    void sameSeedSameWeekAnotherSeedAnotherWeek() {
        List<Candidate> list = list(7, 7, 7);
        Map<SlotKey, Long> picks = breakfasts(0, 1, 2, 3, 4, 5, 6);
        Map<Long, Map<SlotKey, Long>> bySeed = new HashMap<>();
        for (long seed = 1; seed <= 10; seed++) {
            Map<SlotKey, Long> week = WeekVariety.improve(picks, Map.of(Meal.BREAKFAST, list), Set.of(), seed);
            assertThat(week).isEqualTo(WeekVariety.improve(picks, Map.of(Meal.BREAKFAST, list), Set.of(), seed));
            bySeed.put(seed, week);
        }
        assertThat(new HashSet<>(bySeed.values())).hasSizeGreaterThan(1);
    }

    @Test
    void aDishServedAtAnotherMealIsNotTakenTwice() {
        List<Candidate> shared = list(2, 1, 1);
        Map<SlotKey, Long> picks = breakfasts(0, 1);
        picks.put(new SlotKey(DayOfWeek.MONDAY, Meal.LUNCH), 2L);

        Map<SlotKey, Long> result = WeekVariety.improve(picks, Map.of(Meal.BREAKFAST, shared, Meal.LUNCH, shared),
                Set.of(), 1L);

        assertThat(new HashSet<>(result.values())).hasSize(3);
    }
}
