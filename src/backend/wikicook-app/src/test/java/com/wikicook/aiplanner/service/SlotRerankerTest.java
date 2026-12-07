package com.wikicook.aiplanner.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.aiplanner.config.AiPlannerProperties;
import com.wikicook.aiplanner.domain.RankedRecipe;
import com.wikicook.aiplanner.service.SlotReranker.Context;
import com.wikicook.aiplanner.service.SlotReranker.Ranked;
import com.wikicook.aiplanner.service.SlotReranker.WeekDish;
import com.wikicook.mealplan.domain.Meal;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * T084a: the shared ranking of swaps and suggestions (research R15, FR-034, FR-041), on hand-written recipes. Tiers
 * of preferred cuisine first, near duplicates after, then taste + a little reuse, then id; rounds over the categories for variety.
 */
class SlotRerankerTest {

    private static final long VIET = 1;
    private static final long JAPAN = 2;
    // categories
    private static final long NOODLE_SOUP = 10;
    private static final long BREAD = 11;
    private static final long STICKY_RICE = 12;
    private static final long PORRIDGE = 13;
    private static final long STIR_FRY = 14;
    // main ingredients
    private static final long BEEF = 100;
    private static final long RICE_NOODLE = 101;
    private static final long PORK = 102;
    private static final long CHICKEN = 103;
    private static final long EGG = 104;
    private static final long SHRIMP = 105;
    private static final long TOFU = 106;

    private final SlotReranker reranker = new SlotReranker(AiPlannerProperties.Suggestions.DEFAULTS);

    private static String name(long ingredient) {
        return switch ((int) ingredient) {
            case 100 -> "thịt bò";
            case 101 -> "bánh phở";
            case 102 -> "thịt heo";
            case 103 -> "thịt gà";
            case 104 -> "trứng";
            case 105 -> "tôm";
            default -> "đậu phụ";
        };
    }

    private static RankedRecipe recipe(long id, long cuisine, Long category, double rating, int reviews,
                                       float[] embedding, long... ingredients) {
        List<Long> ids = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (long i : ingredients) {
            ids.add(i);
            names.add(name(i));
        }
        return new RankedRecipe(id, "Món " + id, cuisine, cuisine == VIET ? "Việt Nam" : "Nhật Bản", category, ids,
                names, 20, rating, reviews, embedding);
    }

    /** Same rating for all, so only the rule under test decides. */
    private static RankedRecipe plain(long id, long cuisine, Long category, long... ingredients) {
        return recipe(id, cuisine, category, 4.0, 10, null, ingredients);
    }

    private static final RankedRecipe PHO_BO = plain(900, VIET, NOODLE_SOUP, BEEF, RICE_NOODLE);

    private static Context context(DayOfWeek day, List<WeekDish> week, RankedRecipe avoid, Set<Long> preferred,
                                   float[] taste) {
        return new Context(day, week, avoid, preferred, taste);
    }

    private static Context tuesday(List<WeekDish> week) {
        return context(DayOfWeek.TUESDAY, week, null, Set.of(), null);
    }

    private static List<Long> ids(List<Ranked> ranked) {
        return ranked.stream().map(r -> r.recipe().recipeId()).toList();
    }

    @Test
    void preferredCuisineAlwaysComesFirst_clarification2026_10_29() {
        RankedRecipe japaneseFavourite = recipe(1, JAPAN, BREAD, 5.0, 500, null, EGG);
        RankedRecipe vietnameseOk = recipe(2, VIET, STICKY_RICE, 3.0, 10, null, PORK);

        List<Ranked> ranked = reranker.rank(List.of(japaneseFavourite, vietnameseOk),
                context(DayOfWeek.TUESDAY, List.of(), null, Set.of(VIET), null), 5);

        assertThat(ids(ranked)).containsExactly(2L, 1L);
    }

    @Test
    void nearDuplicateOfTheReplacedDishComesAfterADifferentKindDespiteHigherTaste_US7_14() {
        RankedRecipe sameKind = recipe(1, VIET, NOODLE_SOUP, 5.0, 500, null, CHICKEN);
        RankedRecipe otherKind = recipe(2, VIET, BREAD, 3.0, 10, null, EGG);

        List<Ranked> ranked = reranker.rank(List.of(sameKind, otherKind),
                context(DayOfWeek.MONDAY, List.of(new WeekDish(DayOfWeek.MONDAY, Meal.BREAKFAST, PHO_BO)), PHO_BO,
                        Set.of(), null), 5);

        assertThat(ids(ranked)).containsExactly(2L, 1L);
        assertThat(ranked.get(1).nearDup()).isTrue();
    }

    @Test
    void twoSharedMainIngredientsWithAnyDishOfTheWeekIsANearDuplicate_US7_8() {
        RankedRecipe beefNoodleStirFry = recipe(1, VIET, STIR_FRY, 5.0, 500, null, BEEF, RICE_NOODLE);
        RankedRecipe chickenPorridge = recipe(2, VIET, PORRIDGE, 3.0, 10, null, CHICKEN);

        List<Ranked> ranked = reranker.rank(List.of(beefNoodleStirFry, chickenPorridge),
                context(DayOfWeek.SATURDAY, List.of(new WeekDish(DayOfWeek.MONDAY, Meal.BREAKFAST, PHO_BO)), null,
                        Set.of(), null), 5);

        assertThat(ids(ranked)).containsExactly(2L, 1L);
    }

    @Test
    void sameCategoryCountsOnlyOnTheSameOrNextDay_phoOnMondayAndAFridaySlot() {
        RankedRecipe chickenNoodleSoup = recipe(1, VIET, NOODLE_SOUP, 5.0, 500, null, CHICKEN, RICE_NOODLE);
        RankedRecipe porridge = recipe(2, VIET, PORRIDGE, 3.0, 10, null, PORK);
        List<WeekDish> week = List.of(new WeekDish(DayOfWeek.MONDAY, Meal.BREAKFAST, PHO_BO));

        // Friday: Monday is far away and only one ingredient is shared, so the soup is not pushed down
        assertThat(ids(reranker.rank(List.of(chickenNoodleSoup, porridge),
                context(DayOfWeek.FRIDAY, week, null, Set.of(), null), 5))).containsExactly(1L, 2L);
        // Tuesday: next to Monday, same category → after
        assertThat(ids(reranker.rank(List.of(chickenNoodleSoup, porridge), tuesday(week), 5)))
                .containsExactly(2L, 1L);
    }

    @Test
    void breakfastWithOnlyThreeCategoriesStillGivesFiveDishes_twoPasses() {
        List<RankedRecipe> breakfast = List.of(
                recipe(1, VIET, NOODLE_SOUP, 4.9, 100, null, BEEF),
                recipe(2, VIET, NOODLE_SOUP, 4.8, 100, null, CHICKEN),
                recipe(3, VIET, BREAD, 4.7, 100, null, PORK),
                recipe(4, VIET, BREAD, 4.6, 100, null, EGG),
                recipe(5, VIET, STICKY_RICE, 4.5, 100, null, SHRIMP),
                recipe(6, VIET, STICKY_RICE, 4.4, 100, null, TOFU));

        List<Ranked> ranked = reranker.rank(breakfast, tuesday(List.of()), 5);

        // pass 1 takes one per category (1, 3, 5), pass 2 fills with the best left (2, 4); output in ranking order
        assertThat(ids(ranked)).containsExactly(1L, 2L, 3L, 4L, 5L);
    }

    @Test
    void laterRoundsSpreadOverTheCategoriesInsteadOfFillingWithTheBestOne() {
        // the porridges rank highest (same rating, they reuse an ingredient); real data had three of five porridges
        List<RankedRecipe> breakfast = List.of(
                recipe(1, VIET, PORRIDGE, 4.9, 100, null, BEEF),
                recipe(2, VIET, PORRIDGE, 4.9, 100, null, CHICKEN),
                recipe(3, VIET, PORRIDGE, 4.9, 100, null, PORK),
                recipe(4, VIET, BREAD, 4.0, 100, null, EGG),
                recipe(5, VIET, BREAD, 4.0, 100, null, SHRIMP),
                recipe(6, VIET, NOODLE_SOUP, 3.0, 100, null, TOFU));

        List<Ranked> ranked = reranker.rank(breakfast, tuesday(List.of()), 5);

        // round 1: 1, 4, 6; round 2: one more porridge and one more bread
        assertThat(ids(ranked)).containsExactly(1L, 2L, 4L, 5L, 6L);
    }

    @Test
    void neverTwoDishesSharingTwoMainIngredients_FR_034() {
        List<RankedRecipe> pool = List.of(
                recipe(1, VIET, NOODLE_SOUP, 4.9, 100, null, BEEF, RICE_NOODLE),
                recipe(2, VIET, STIR_FRY, 4.8, 100, null, BEEF, RICE_NOODLE),
                recipe(3, VIET, NOODLE_SOUP, 4.7, 100, null, BEEF, EGG),
                recipe(4, VIET, BREAD, 4.6, 100, null, PORK, RICE_NOODLE));

        List<Ranked> ranked = reranker.rank(pool, tuesday(List.of()), 5);

        assertThat(ids(ranked)).containsExactly(1L, 3L, 4L);
        for (Ranked a : ranked) {
            for (Ranked b : ranked) {
                if (a != b) {
                    List<Long> shared = new ArrayList<>(a.recipe().mainIngredientIds());
                    shared.retainAll(b.recipe().mainIngredientIds());
                    assertThat(shared).hasSizeLessThan(2);
                }
            }
        }
    }

    @Test
    void tasteIsTheCosineToTheTasteVectorWhenBothExist_US7_13() {
        float[] taste = {1, 0};
        RankedRecipe close = recipe(1, VIET, BREAD, 3.0, 10, new float[] {0.9f, 0.1f}, EGG);
        RankedRecipe far = recipe(2, VIET, PORRIDGE, 5.0, 500, new float[] {0, 1}, PORK);

        assertThat(ids(reranker.rank(List.of(far, close),
                context(DayOfWeek.TUESDAY, List.of(), null, Set.of(), taste), 5))).containsExactly(1L, 2L);
    }

    @Test
    void withoutTasteTheSmoothedRatingDecides_fiveStarsOnceAfterManyGoodReviews() {
        RankedRecipe oneFive = recipe(1, VIET, BREAD, 5.0, 1, null, EGG);
        RankedRecipe manyGood = recipe(2, VIET, PORRIDGE, 4.6, 200, null, PORK);

        assertThat(ids(reranker.rank(List.of(oneFive, manyGood), tuesday(List.of()), 5))).containsExactly(2L, 1L);
    }

    @Test
    void aRecipeWithoutEmbeddingIsStillRankedByItsRating_FR_029() {
        float[] taste = {1, 0};
        RankedRecipe embedded = recipe(1, VIET, BREAD, 4.0, 10, new float[] {0, 1}, EGG);
        RankedRecipe notEmbedded = recipe(2, VIET, PORRIDGE, 4.8, 300, null, PORK);

        List<Ranked> ranked = reranker.rank(List.of(embedded, notEmbedded),
                context(DayOfWeek.TUESDAY, List.of(), null, Set.of(), taste), 5);

        assertThat(ids(ranked)).containsExactly(2L, 1L);
    }

    @Test
    void reuseOnlyBreaksNearTies() {
        List<WeekDish> week = List.of(new WeekDish(DayOfWeek.THURSDAY, Meal.DINNER, plain(800, VIET, STIR_FRY, PORK)));
        RankedRecipe sharesPork = recipe(2, VIET, BREAD, 4.0, 10, null, PORK);
        RankedRecipe noShare = recipe(1, VIET, PORRIDGE, 4.0, 10, null, EGG);
        // a clearly better rating is not beaten by sharing an ingredient
        RankedRecipe better = recipe(3, VIET, STICKY_RICE, 4.9, 300, null, TOFU);

        assertThat(ids(reranker.rank(List.of(noShare, sharesPork, better),
                context(DayOfWeek.MONDAY, week, null, Set.of(), null), 5))).containsExactly(3L, 2L, 1L);
    }

    @Test
    void reuseNeverLiftsANearDuplicateNorCountsTheReplacedDish() {
        RankedRecipe sharesWithAvoid = recipe(1, VIET, BREAD, 4.0, 10, null, BEEF);
        RankedRecipe nearDup = recipe(2, VIET, NOODLE_SOUP, 4.0, 10, null, PORK);
        RankedRecipe other = recipe(3, VIET, PORRIDGE, 4.0, 10, null, EGG);
        List<WeekDish> week = List.of(new WeekDish(DayOfWeek.MONDAY, Meal.BREAKFAST, PHO_BO),
                new WeekDish(DayOfWeek.WEDNESDAY, Meal.LUNCH, plain(801, VIET, STIR_FRY, PORK)));

        List<Ranked> ranked = reranker.rank(List.of(nearDup, sharesWithAvoid, other),
                context(DayOfWeek.MONDAY, week, PHO_BO, Set.of(), null), 5);

        // beef is shared only with the dish being replaced: no reuse, so id decides between 1 and 3
        assertThat(ids(ranked)).containsExactly(1L, 3L, 2L);
        assertThat(ranked.get(0).sharedIngredientName()).isNull();
        // the near duplicate shares pork with Wednesday: it says so but still comes last
        assertThat(ranked.get(2).sharedIngredientName()).isEqualTo("thịt heo");
        assertThat(ranked.get(2).sharedWithDay()).isEqualTo(DayOfWeek.WEDNESDAY);
    }

    @Test
    void sharedIngredientPointsToTheNearestDay_FR_035() {
        List<WeekDish> week = List.of(
                new WeekDish(DayOfWeek.MONDAY, Meal.DINNER, plain(800, VIET, STIR_FRY, CHICKEN)),
                new WeekDish(DayOfWeek.FRIDAY, Meal.LUNCH, plain(801, VIET, STIR_FRY, CHICKEN)));
        RankedRecipe chickenPorridge = plain(1, VIET, PORRIDGE, CHICKEN, EGG);

        Ranked ranked = reranker.rank(List.of(chickenPorridge),
                context(DayOfWeek.THURSDAY, week, null, Set.of(), null), 5).get(0);

        assertThat(ranked.sharedIngredientName()).isEqualTo("thịt gà");
        assertThat(ranked.sharedWithDay()).isEqualTo(DayOfWeek.FRIDAY);
    }

    @Test
    void sameInputSameOrderAndTiesGoByRecipeId() {
        List<RankedRecipe> pool = new ArrayList<>(List.of(
                plain(5, VIET, BREAD, EGG), plain(3, VIET, PORRIDGE, PORK), plain(4, VIET, STICKY_RICE, TOFU)));
        List<Long> first = ids(reranker.rank(pool, tuesday(List.of()), 5));
        Collections.reverse(pool);

        assertThat(first).containsExactly(3L, 4L, 5L);
        assertThat(ids(reranker.rank(pool, tuesday(List.of()), 5))).isEqualTo(first);
    }

    @Test
    void fewerCandidatesThanAskedGivesWhatThereIs_US7_6() {
        assertThat(reranker.rank(List.of(plain(1, VIET, BREAD, EGG)), tuesday(List.of()), 5)).hasSize(1);
        assertThat(reranker.rank(List.of(), tuesday(List.of()), 5)).isEmpty();
    }
}
