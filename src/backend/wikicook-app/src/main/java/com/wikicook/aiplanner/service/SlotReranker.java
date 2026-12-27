package com.wikicook.aiplanner.service;

import com.wikicook.aiplanner.config.AiPlannerProperties;
import com.wikicook.aiplanner.domain.RankedRecipe;
import com.wikicook.mealplan.domain.Meal;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * The ranking shared by the swaps of a draft and "Gợi ý cho bạn" (research R15, FR-034, FR-035, FR-041). Pure Java:
 * no database, no provider. Sort key: preferred cuisine first, near duplicates after, then the dishes whose turn it is
 * this day ({@link RankedRecipe#turn}), then {@code taste + w·reuse} descending, then the order they were read in.
 * Rounds keep the list varied: first one dish per category, then at most one more per category each round, never two
 * dishes sharing two main ingredients.
 */
@Component
public class SlotReranker {

    /** Two dishes sharing this many main ingredients are the same kind of dish. */
    static final int SAME_KIND_INGREDIENTS = 2;
    private static final double REUSE_SCALE = 5;

    /** A dish of the week the slot is ranked against. */
    public record WeekDish(DayOfWeek day, Meal meal, RankedRecipe recipe) {
    }

    /**
     * Where the ranked dish will go.
     *
     * @param week      the draft and the dishes already planned
     * @param avoid     the dish being replaced, or {@code null}
     * @param taste     the user's taste vector, or {@code null}
     */
    public record Context(DayOfWeek day, List<WeekDish> week, RankedRecipe avoid, Set<Long> preferredCuisineIds,
                          float[] taste) {

        public Context {
            week = List.copyOf(week);
            preferredCuisineIds = Set.copyOf(preferredCuisineIds);
        }
    }

    /**
     * A ranked dish.
     *
     * @param sharedIngredientName a main ingredient shared with another dish of the week (not the replaced one)
     * @param sharedWithDay        the day of that dish nearest to the slot; {@code null} with no shared ingredient
     */
    public record Ranked(RankedRecipe recipe, boolean nearDup, double score, String sharedIngredientName,
                         DayOfWeek sharedWithDay) {
    }

    private final AiPlannerProperties.Suggestions settings;

    @Autowired
    public SlotReranker(AiPlannerProperties properties) {
        this(properties.suggestions());
    }

    SlotReranker(AiPlannerProperties.Suggestions settings) {
        this.settings = settings;
    }

    /** At most {@code limit} dishes of {@code candidates}, best first; fewer when variety does not allow more. */
    public List<Ranked> rank(List<RankedRecipe> candidates, Context context, int limit) {
        boolean preferring = !context.preferredCuisineIds().isEmpty();
        Comparator<Ranked> order = Comparator
                .comparing((Ranked r) -> preferring && !context.preferredCuisineIds().contains(r.recipe().cuisineId()))
                .thenComparing(Ranked::nearDup)
                .thenComparingInt(r -> r.recipe().turn())
                .thenComparing(Ranked::score, Comparator.reverseOrder())
                .thenComparingInt(r -> r.recipe().place())
                .thenComparingLong(r -> r.recipe().recipeId());
        List<Ranked> sorted = candidates.stream()
                .filter(Objects::nonNull)
                .map(recipe -> score(recipe, context))
                .sorted(order)
                .toList();

        List<Ranked> taken = new ArrayList<>();
        Set<Long> takenIds = new HashSet<>();
        // round r takes, in ranking order, dishes whose category has fewer than r dishes taken: round 1 is one per
        // category, later rounds spread over the categories rather than filling with the best one
        boolean added = true;
        for (int round = 1; added && taken.size() < limit; round++) {
            added = false;
            for (Ranked next : sorted) {
                if (taken.size() == limit) {
                    break;
                }
                if (takenIds.contains(next.recipe().recipeId())) {
                    continue;
                }
                long sameCategory = taken.stream().filter(t -> sameCategory(t.recipe(), next.recipe())).count();
                boolean newKind = taken.stream().noneMatch(t -> sameIngredients(t.recipe(), next.recipe()));
                if (newKind && sameCategory < round) {
                    taken.add(next);
                    takenIds.add(next.recipe().recipeId());
                    added = true;
                }
            }
        }
        return taken.stream().sorted(order).toList();
    }

    private Ranked score(RankedRecipe recipe, Context context) {
        RankedRecipe avoid = context.avoid();
        boolean nearDup = avoid != null && similar(recipe, avoid);
        for (WeekDish dish : context.week()) {
            if (sameIngredients(recipe, dish.recipe())
                    || (Math.abs(dish.day().ordinal() - context.day().ordinal()) <= 1
                        && sameCategory(recipe, dish.recipe()))) {
                nearDup = true;
            }
        }

        // reuse and the shared ingredient look at the week without the dish being replaced
        Set<Long> weekIngredients = new HashSet<>();
        String sharedName = null;
        DayOfWeek sharedDay = null;
        int sharedDistance = Integer.MAX_VALUE;
        for (WeekDish dish : context.week()) {
            if (avoid != null && dish.recipe().recipeId() == avoid.recipeId()) {
                continue;
            }
            weekIngredients.addAll(dish.recipe().mainIngredientIds());
            int distance = Math.abs(dish.day().ordinal() - context.day().ordinal());
            for (int i = 0; i < recipe.mainIngredientIds().size(); i++) {
                if (dish.recipe().mainIngredientIds().contains(recipe.mainIngredientIds().get(i))) {
                    if (distance < sharedDistance) {
                        sharedDistance = distance;
                        sharedDay = dish.day();
                        sharedName = recipe.mainIngredientNames().get(i);
                    }
                    break;
                }
            }
        }
        long reused = recipe.mainIngredientIds().stream().distinct().filter(weekIngredients::contains).count();
        double reuse = Math.min(1, reused / REUSE_SCALE);
        double score = taste(recipe, context.taste()) + settings.weights().reuse() * reuse;
        return new Ranked(recipe, nearDup, score, sharedName, sharedDay);
    }

    /** Cosine to the taste vector when both exist, else the smoothed rating in [0, 1] (Bayesian average). */
    private double taste(RankedRecipe recipe, float[] taste) {
        if (taste != null && recipe.embedding() != null && taste.length == recipe.embedding().length) {
            return cosine(taste, recipe.embedding());
        }
        double c = settings.ratingPriorWeight();
        double n = recipe.reviewCount();
        double denominator = n + c;
        double smoothed = denominator == 0 ? settings.ratingPriorMean()
                : (n * recipe.ratingAvg() + c * settings.ratingPriorMean()) / denominator;
        return smoothed / 5;
    }

    private static double cosine(float[] a, float[] b) {
        double dot = 0;
        double na = 0;
        double nb = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            na += a[i] * a[i];
            nb += b[i] * b[i];
        }
        return na == 0 || nb == 0 ? 0 : dot / Math.sqrt(na * nb);
    }

    static boolean similar(RankedRecipe a, RankedRecipe b) {
        return sameCategory(a, b) || sameIngredients(a, b);
    }

    private static boolean sameCategory(RankedRecipe a, RankedRecipe b) {
        return a.categoryId() != null && a.categoryId().equals(b.categoryId());
    }

    private static boolean sameIngredients(RankedRecipe a, RankedRecipe b) {
        return a.mainIngredientIds().stream().distinct().filter(b.mainIngredientIds()::contains).count()
                >= SAME_KIND_INGREDIENTS;
    }
}
