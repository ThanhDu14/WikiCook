package com.wikicook.aiplanner.service;

import com.wikicook.aiplanner.domain.Candidate;
import com.wikicook.mealplan.domain.Meal;
import com.wikicook.mealplan.domain.SlotKey;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Makes a filled week repeat itself as little as its candidates allow (research R7a), whoever filled it: the LLM or
 * {@link BackupPlanner}. Moves dishes between days, then swaps them for unused candidates of the same meal, as long as
 * that lowers the repeats, most important first: dishes of a category within one meal, the same on two days running,
 * the same main (first) ingredient, a category shared with another meal of the same or the next day. Slots stay
 * filled, a preferred cuisine is never given up for variety, and the result is the same for the same seed.
 */
final class WeekVariety {

    /** Each weight outgrows all the lighter repeats a week of 21 dishes can have. */
    private static final long SAME_CATEGORY_IN_MEAL = 10_000_000;
    private static final long SAME_CATEGORY_NEXT_DAY = 100_000;
    private static final long SAME_MAIN_INGREDIENT = 300;
    private static final long SAME_CATEGORY_OTHER_MEAL = 1;

    private WeekVariety() {
    }

    /**
     * @param picks chosen recipe per slot; a pick that is not among the candidates of its meal is left as it is
     * @return a dish for each slot of {@code picks}, from {@code candidates}, none twice
     */
    static Map<SlotKey, Long> improve(Map<SlotKey, Long> picks, Map<Meal, List<Candidate>> candidates,
                                      Set<Long> preferredCuisineIds, Long seed) {
        Map<SlotKey, Candidate> week = new TreeMap<>();
        picks.forEach((slot, id) -> candidates.getOrDefault(slot.meal(), List.of()).stream()
                .filter(candidate -> candidate.recipeId() == id).findFirst()
                .ifPresent(candidate -> week.put(slot, candidate)));
        Set<Long> used = new HashSet<>(picks.values());
        // every change lowers the cost, a whole number that is never negative, so this ends
        boolean changed = true;
        while (changed) {
            changed = false;
            for (Meal meal : Meal.values()) {
                changed |= arrange(meal, week);
            }
            changed |= replaceOne(week, candidates, used, preferredCuisineIds, seed);
        }
        Map<SlotKey, Long> result = new TreeMap<>(picks);
        week.forEach((slot, candidate) -> result.put(slot, candidate.recipeId()));
        return result;
    }

    /** Puts the dishes of a meal on the days where they repeat least; false when they already are. */
    private static boolean arrange(Meal meal, Map<SlotKey, Candidate> week) {
        List<SlotKey> slots = week.keySet().stream().filter(slot -> slot.meal() == meal).toList();
        List<Candidate> dishes = slots.stream().map(week::get).toList();
        Map<SlotKey, Candidate> otherMeals = new TreeMap<>(week);
        otherMeals.keySet().removeAll(slots);
        int n = slots.size();
        long[][] repeats = new long[n][n]; // of dish d with the other meals when it is put at slot s
        int[] order = new int[n];
        for (int s = 0; s < n; s++) {
            order[s] = s;
            for (int d = 0; d < n; d++) {
                repeats[s][d] = cost(slots.get(s), dishes.get(d), otherMeals);
            }
        }
        long now = 0;
        for (int s = 0; s < n; s++) {
            now += repeats[s][s] + nextDay(slots, dishes, order, s);
        }
        int[] best = new int[n];
        if (!place(slots, dishes, repeats, order, 0, 0, new long[] {now}, best)) {
            return false;
        }
        for (int s = 0; s < n; s++) {
            week.put(slots.get(s), dishes.get(best[s]));
        }
        return true;
    }

    /**
     * Tries each order of the dishes from slot {@code s} on that can still cost less than {@code bestCost[0]}. Repeats
     * within the meal that do not depend on the day are the same for all of them and left out.
     */
    private static boolean place(List<SlotKey> slots, List<Candidate> dishes, long[][] repeats, int[] order, int s,
                                 long cost, long[] bestCost, int[] best) {
        if (cost >= bestCost[0]) {
            return false;
        }
        if (s == order.length) {
            bestCost[0] = cost;
            System.arraycopy(order, 0, best, 0, s);
            return true;
        }
        boolean found = false;
        for (int i = s; i < order.length; i++) {
            swap(order, s, i);
            long more = repeats[s][order[s]] + nextDay(slots, dishes, order, s);
            found |= place(slots, dishes, repeats, order, s + 1, cost + more, bestCost, best);
            swap(order, s, i);
        }
        return found;
    }

    private static void swap(int[] order, int a, int b) {
        int kept = order[a];
        order[a] = order[b];
        order[b] = kept;
    }

    /** The cost of slot {@code s} having the category of the slot the day before. */
    private static long nextDay(List<SlotKey> slots, List<Candidate> dishes, int[] order, int s) {
        return s > 0 && slots.get(s).day().getValue() - slots.get(s - 1).day().getValue() == 1
                && sameCategory(dishes.get(order[s]), dishes.get(order[s - 1])) ? SAME_CATEGORY_NEXT_DAY : 0;
    }

    /** Applies the replacement that lowers the repeats most; false when there is none. */
    private static boolean replaceOne(Map<SlotKey, Candidate> week, Map<Meal, List<Candidate>> candidates,
                                      Set<Long> used, Set<Long> preferredCuisineIds, Long seed) {
        long bestChange = 0;
        SlotKey bestSlot = null;
        Candidate best = null;
        for (SlotKey slot : week.keySet()) {
            long now = cost(slot, week.get(slot), week);
            boolean preferred = isPreferred(week.get(slot), preferredCuisineIds);
            for (Candidate candidate : candidates.getOrDefault(slot.meal(), List.of())) {
                if (used.contains(candidate.recipeId()) || preferred && !isPreferred(candidate, preferredCuisineIds)) {
                    continue;
                }
                long change = cost(slot, candidate, week) - now;
                if (change < bestChange
                        || slot.equals(bestSlot) && change == bestChange && BackupPlanner.before(candidate, best, seed)) {
                    bestChange = change;
                    bestSlot = slot;
                    best = candidate;
                }
            }
        }
        if (best == null) {
            return false;
        }
        used.remove(week.put(bestSlot, best).recipeId());
        used.add(best.recipeId());
        return true;
    }

    private static boolean isPreferred(Candidate candidate, Set<Long> preferredCuisineIds) {
        return candidate.cuisineId() != null && preferredCuisineIds.contains(candidate.cuisineId());
    }

    /** What {@code dish} at {@code slot} repeats of {@code week}, leaving out the dish now at {@code slot}. */
    private static long cost(SlotKey slot, Candidate dish, Map<SlotKey, Candidate> week) {
        long cost = 0;
        for (Map.Entry<SlotKey, Candidate> entry : week.entrySet()) {
            SlotKey other = entry.getKey();
            if (other.equals(slot)) {
                continue;
            }
            boolean sameMeal = other.meal() == slot.meal();
            int days = Math.abs(other.day().getValue() - slot.day().getValue());
            if (sameCategory(dish, entry.getValue())) {
                cost += sameMeal ? SAME_CATEGORY_IN_MEAL + (days == 1 ? SAME_CATEGORY_NEXT_DAY : 0)
                        : days <= 1 ? SAME_CATEGORY_OTHER_MEAL : 0;
            }
            if ((sameMeal || days <= 1) && sameMainIngredient(dish, entry.getValue())) {
                cost += SAME_MAIN_INGREDIENT;
            }
        }
        return cost;
    }

    private static boolean sameCategory(Candidate a, Candidate b) {
        return a.categoryId() != null && a.categoryId().equals(b.categoryId());
    }

    private static boolean sameMainIngredient(Candidate a, Candidate b) {
        return !a.mainIngredientIds().isEmpty() && !b.mainIngredientIds().isEmpty()
                && a.mainIngredientIds().getFirst().equals(b.mainIngredientIds().getFirst());
    }
}
