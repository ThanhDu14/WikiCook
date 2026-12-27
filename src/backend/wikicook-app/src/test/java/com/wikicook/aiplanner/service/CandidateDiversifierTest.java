package com.wikicook.aiplanner.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.aiplanner.domain.Candidate;
import com.wikicook.mealplan.domain.Meal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/** T111: a candidate list close to the query but not crowded with one kind of dish. */
class CandidateDiversifierTest {

    private static Candidate c(long id, Long category, Long firstIngredient) {
        List<Long> ingredients = firstIngredient == null ? List.of() : List.of(firstIngredient, 500L + id);
        return new Candidate(id, "Món " + id, Set.of(Meal.LUNCH), 20, 1L, "Việt Nam", category, ingredients,
                List.of(), 0);
    }

    private static List<Long> ids(List<Candidate> candidates) {
        return candidates.stream().map(Candidate::recipeId).toList();
    }

    @Test
    void keepsTheOrderWhenNothingRepeats() {
        List<Candidate> ranked = List.of(c(1, 1L, 101L), c(2, 2L, 102L), c(3, 3L, 103L), c(4, 4L, 104L));

        assertThat(ids(CandidateDiversifier.pick(ranked, 3, null))).containsExactly(1L, 2L, 3L);
    }

    @Test
    void pushesBackRecipesOfACategoryAlreadyChosen() {
        List<Candidate> ranked = List.of(c(1, 1L, 101L), c(2, 1L, 102L), c(3, 1L, 103L), c(4, 2L, 104L),
                c(5, 3L, 105L));

        assertThat(ids(CandidateDiversifier.pick(ranked, 3, null))).containsExactly(1L, 4L, 5L);
    }

    @Test
    void pushesBackRecipesWithTheSameFirstIngredient() {
        List<Candidate> ranked = List.of(c(1, 1L, 100L), c(2, 2L, 100L), c(3, 3L, 100L), c(4, 4L, 200L));

        assertThat(ids(CandidateDiversifier.pick(ranked, 2, null))).containsExactly(1L, 4L);
    }

    @Test
    void missingCategoryOrIngredientsAreNotARepeat() {
        List<Candidate> ranked = List.of(c(1, null, null), c(2, null, null), c(3, 3L, 103L));

        assertThat(ids(CandidateDiversifier.pick(ranked, 2, null))).containsExactly(1L, 2L);
    }

    @Test
    void returnsEveryCandidateWhenThereAreNoMoreThanK() {
        List<Candidate> ranked = List.of(c(1, 1L, 100L), c(2, 1L, 100L));

        assertThat(ids(CandidateDiversifier.pick(ranked, 5, null))).containsExactlyInAnyOrder(1L, 2L);
        assertThat(CandidateDiversifier.pick(List.of(), 5, null)).isEmpty();
    }

    @Test
    void sameInputSameOutput() {
        List<Candidate> ranked = List.of(c(1, 1L, 100L), c(2, 1L, 100L), c(3, 2L, 200L), c(4, 2L, 100L),
                c(5, 3L, 300L), c(6, 1L, 300L));

        assertThat(CandidateDiversifier.pick(ranked, 4, null)).isEqualTo(CandidateDiversifier.pick(ranked, 4, null));
    }

    /** 60 dishes, best first: the 40 closest all of category 1, then ten of category 2 and ten of category 3. */
    private static List<Candidate> lopsided() {
        List<Candidate> list = new ArrayList<>();
        for (long id = 1; id <= 60; id++) {
            list.add(c(id, id <= 40 ? 1L : id <= 50 ? 2L : 3L, 100 + id));
        }
        return list;
    }

    private static Map<Long, Long> perCategory(List<Candidate> candidates) {
        return candidates.stream().collect(Collectors.groupingBy(Candidate::categoryId, Collectors.counting()));
    }

    @Test
    void placesAreSharedEquallyBetweenCategories() {
        assertThat(perCategory(CandidateDiversifier.pick(lopsided(), 21, null)))
                .isEqualTo(Map.of(1L, 7L, 2L, 7L, 3L, 7L));
        assertThat(perCategory(CandidateDiversifier.pick(lopsided(), 21, 5L)))
                .isEqualTo(Map.of(1L, 7L, 2L, 7L, 3L, 7L));
    }

    @Test
    void smallCategoriesGiveTheirPlacesToTheOthers() {
        List<Candidate> ranked = new ArrayList<>(lopsided().subList(0, 41)); // one dish outside category 1

        assertThat(perCategory(CandidateDiversifier.pick(ranked, 21, 5L))).isEqualTo(Map.of(1L, 20L, 2L, 1L));
    }

    @Test
    void farCategoriesAreOnlyUsedWhenTheCloseOnesRunOut() { // dips and sauces are no dinner
        List<Candidate> ranked = new ArrayList<>();
        for (long id = 0; id < 60; id++) {
            ranked.add(c(id, id / 5, 100 + id)); // 12 categories of five, one after the other
        }

        assertThat(perCategory(CandidateDiversifier.pick(ranked, 20, 5L)).keySet())
                .containsExactlyInAnyOrder(0L, 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);
        assertThat(CandidateDiversifier.pick(ranked, 55, 5L)).hasSize(55);
        assertThat(CandidateDiversifier.pick(ranked.subList(0, 60), 8, null)).hasSize(8);
    }

    @Test
    void seedChangesTheDishesButStaysCloseAndRepeatable() {
        Set<List<Long>> lists = new HashSet<>();
        for (long seed = 1; seed <= 10; seed++) {
            List<Long> ids = ids(CandidateDiversifier.pick(lopsided(), 6, seed));
            assertThat(ids).isEqualTo(ids(CandidateDiversifier.pick(lopsided(), 6, seed)));
            // 2 places per category, drawn among its closest 3 x 2
            assertThat(ids).allMatch(id -> id <= 6 || id > 40 && id <= 46 || id > 50 && id <= 56);
            lists.add(ids);
        }
        assertThat(lists).hasSizeGreaterThan(3);
    }
}
