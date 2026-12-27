package com.wikicook.aiplanner.service;

import com.wikicook.aiplanner.domain.Candidate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Picks {@code k} candidates from a longer list ranked by closeness, sharing the places equally between categories so
 * the LLM is not offered twenty variations of one dish: each step takes a dish of the category chosen least, among
 * those the one whose first (main) ingredient was chosen least, then the closest. Only the closest
 * categories take part, enough for a week without a repeat, so dips are not offered as dinner for variety's sake; the
 * others fill what those leave. A list with no repeats keeps its order. Deterministic for the same seed.
 */
final class CandidateDiversifier {

    /** A meal has at most seven slots, so this many categories always give it a week without a repeat. */
    static final int MIN_CATEGORIES = 7;
    /** Longer lists take more categories, as long as each gets this many places. */
    static final int PLACES_PER_CATEGORY = 2;
    /** With a seed, a category's dishes are drawn among this many times its places, taken from its closest ones. */
    static final int SEED_CHOICE = 3;

    private CandidateDiversifier() {
    }

    /** @param seed one per generation; {@code null}: the closest dishes of each category */
    static List<Candidate> pick(List<Candidate> ranked, int k, Long seed) {
        Set<Long> closest = ranked.stream().map(Candidate::categoryId).distinct()
                .limit(Math.max(MIN_CATEGORIES, k / PLACES_PER_CATEGORY)).collect(Collectors.toSet());
        List<Candidate> left = seed == null ? new ArrayList<>(ranked) : shuffled(ranked, closest, k, seed);
        Map<Long, Integer> categories = new HashMap<>();
        Map<Long, Integer> firstIngredients = new HashMap<>();
        // min keeps the first of equals: the closer one, as the list is in rank order
        Comparator<Candidate> order = Comparator
                .comparing((Candidate candidate) -> !closest.contains(candidate.categoryId()))
                .thenComparingInt(candidate -> count(categories, candidate.categoryId()))
                .thenComparingInt(candidate -> count(firstIngredients, firstIngredient(candidate)));
        List<Candidate> chosen = new ArrayList<>(Math.min(k, ranked.size()));
        while (chosen.size() < k && !left.isEmpty()) {
            Candidate taken = Collections.min(left, order);
            left.remove(taken);
            chosen.add(taken);
            add(categories, taken.categoryId());
            add(firstIngredients, firstIngredient(taken));
        }
        return chosen;
    }

    /**
     * The same list with the closest dishes of each category changing places among themselves. Only dishes of the same
     * cuisine do, so a preferred cuisine stays ahead.
     */
    private static List<Candidate> shuffled(List<Candidate> ranked, Set<Long> closest, int k, long seed) {
        Map<Long, Integer> sizes = new HashMap<>();
        ranked.stream().filter(candidate -> closest.contains(candidate.categoryId()))
                .forEach(candidate -> sizes.merge(candidate.categoryId(), 1, Integer::sum));
        int window = SEED_CHOICE * places(sizes.values(), k);
        Map<Long, Integer> seen = new HashMap<>();
        Map<List<Long>, List<Integer>> groups = new LinkedHashMap<>();
        for (int i = 0; i < ranked.size(); i++) {
            Candidate candidate = ranked.get(i);
            if (seen.merge(candidate.categoryId(), 1, Integer::sum) <= window) {
                groups.computeIfAbsent(Arrays.asList(candidate.categoryId(), candidate.cuisineId()),
                        key -> new ArrayList<>()).add(i);
            }
        }
        List<Candidate> result = new ArrayList<>(ranked);
        Random random = new Random(seed);
        for (List<Integer> positions : groups.values()) {
            List<Integer> from = new ArrayList<>(positions);
            Collections.shuffle(from, random);
            for (int i = 0; i < positions.size(); i++) {
                result.set(positions.get(i), ranked.get(from.get(i)));
            }
        }
        return result;
    }

    /** Most places one category gets when {@code k} are shared equally between categories of these sizes. */
    private static int places(Collection<Integer> sizes, int k) {
        int places = 1;
        while (true) {
            int level = places;
            int filled = sizes.stream().mapToInt(size -> Math.min(size, level)).sum();
            if (filled >= k || sizes.stream().allMatch(size -> size <= level)) {
                return places;
            }
            places++;
        }
    }

    private static Long firstIngredient(Candidate candidate) {
        return candidate.mainIngredientIds().isEmpty() ? null : candidate.mainIngredientIds().getFirst();
    }

    private static int count(Map<Long, Integer> counts, Long key) {
        return key == null ? 0 : counts.getOrDefault(key, 0);
    }

    private static void add(Map<Long, Integer> counts, Long key) {
        if (key != null) {
            counts.merge(key, 1, Integer::sum);
        }
    }
}
