package com.wikicook.aiplanner.service;

import com.wikicook.ai.embedding.EmbeddingClient;
import com.wikicook.aiplanner.config.AiPlannerProperties;
import com.wikicook.aiplanner.domain.RankedRecipe;
import com.wikicook.aiplanner.domain.RecipeCard;
import com.wikicook.aiplanner.dto.AlternativeOption;
import com.wikicook.aiplanner.dto.SlotAlternatives;
import com.wikicook.aiplanner.repository.RecipeCardQuery;
import com.wikicook.aiplanner.repository.RerankFeatureQuery;
import com.wikicook.aiplanner.repository.TasteProfileQuery;
import com.wikicook.aiplanner.service.SlotReranker.Context;
import com.wikicook.aiplanner.service.SlotReranker.Ranked;
import com.wikicook.aiplanner.service.SlotReranker.WeekDish;
import com.wikicook.mealplan.api.PlannedItem;
import com.wikicook.mealplan.domain.Meal;
import com.wikicook.mealplan.domain.SlotKey;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.springframework.stereotype.Component;

/**
 * The ranked alternatives sent with a draft (FR-039, research R15): for each filled or "Chọn món" meal, a wide pool
 * of the meal's recipes eligible in the same generation (so within its hard rules) that are not in the draft nor
 * planned, ranked by {@link SlotReranker} against the dish in the meal. Each day has its own pool (FR-034a), read
 * with one query per meal, not taken from the generation's candidates: those are few and mostly used by the draft
 * itself, which left swaps of one kind only. Reads the database only; never calls a provider.
 */
@Component
public class DraftAlternativesBuilder {

    private final SlotReranker reranker;
    private final RerankFeatureQuery features;
    private final RecipeCardQuery cards;
    private final TasteProfileQuery taste;
    private final EmbeddingClient embeddingClient;
    private final int perSlot;
    private final int poolSize;

    public DraftAlternativesBuilder(SlotReranker reranker, RerankFeatureQuery features, RecipeCardQuery cards,
                                    TasteProfileQuery taste, EmbeddingClient embeddingClient,
                                    AiPlannerProperties properties) {
        this.reranker = reranker;
        this.features = features;
        this.cards = cards;
        this.taste = taste;
        this.embeddingClient = embeddingClient;
        this.perSlot = properties.suggestions().alternativesPerSlot();
        this.poolSize = properties.suggestions().poolSize();
    }

    /**
     * @param picks      the draft: recipe per filled meal
     * @param chooseSlots meals left for the user
     * @param eligible   the recipes of each meal allowed by the generation's hard rules
     * @param planned    dishes already in the week
     * @param seed       one per generation, so "Tạo lại" also changes the alternatives
     * @return alternatives per meal, in day → meal order
     */
    public List<SlotAlternatives> build(long userId, Map<SlotKey, Long> picks, List<SlotKey> chooseSlots,
                                        Map<Meal, List<Long>> eligible, List<PlannedItem> planned,
                                        Set<Long> preferredCuisineIds, long seed) {
        Set<SlotKey> slots = new TreeSet<>(picks.keySet());
        slots.addAll(chooseSlots);
        if (slots.isEmpty()) {
            return List.of();
        }
        Set<Long> taken = new HashSet<>(picks.values());
        planned.forEach(item -> taken.add(item.recipeId()));
        String model = embeddingClient.model();
        // one read for the dishes of the week, one pool per meal, one taste vector for the whole draft
        Map<Long, RankedRecipe> byId = new HashMap<>(features.features(taken, model));
        float[] tasteVector = taste.tasteVector(userId).orElse(null);
        Map<Meal, Map<DayOfWeek, List<RankedRecipe>>> pools = new EnumMap<>(Meal.class);
        Map<Meal, Set<DayOfWeek>> days = new EnumMap<>(Meal.class);
        slots.forEach(slot -> days.computeIfAbsent(slot.meal(), meal -> EnumSet.noneOf(DayOfWeek.class))
                .add(slot.day()));
        for (Meal meal : days.keySet()) {
            pools.put(meal, features.pools(
                    eligible.getOrDefault(meal, List.of()).stream().filter(id -> !taken.contains(id)).toList(),
                    preferredCuisineIds, tasteVector, model, poolSize, seed, days.get(meal)));
        }

        List<WeekDish> week = new ArrayList<>();
        picks.forEach((slot, id) -> addDish(week, byId, slot, id));
        planned.forEach(item -> addDish(week, byId, new SlotKey(item.day(), item.meal()), item.recipeId()));

        Map<SlotKey, List<Ranked>> ranked = new LinkedHashMap<>();
        Set<Long> shown = new HashSet<>();
        for (SlotKey slot : slots) {
            List<RankedRecipe> pool = pools.get(slot.meal()).get(slot.day());
            Long current = picks.get(slot);
            RankedRecipe avoid = current == null ? null : byId.get(current);
            List<Ranked> best = reranker.rank(pool, new Context(slot.day(), week, avoid, preferredCuisineIds,
                    tasteVector), perSlot);
            ranked.put(slot, best);
            best.forEach(r -> shown.add(r.recipe().recipeId()));
        }

        Map<Long, RecipeCard> cardsById = cards.cards(shown);
        List<SlotAlternatives> result = new ArrayList<>();
        ranked.forEach((slot, best) -> result.add(new SlotAlternatives(slot.day(), slot.meal(), best.stream()
                .filter(r -> cardsById.containsKey(r.recipe().recipeId()))
                .map(r -> option(r.recipe(), cardsById.get(r.recipe().recipeId())))
                .toList())));
        return result;
    }

    private static void addDish(List<WeekDish> week, Map<Long, RankedRecipe> byId, SlotKey slot, long recipeId) {
        RankedRecipe recipe = byId.get(recipeId);
        if (recipe != null) {
            week.add(new WeekDish(slot.day(), slot.meal(), recipe));
        }
    }

    private static AlternativeOption option(RankedRecipe recipe, RecipeCard card) {
        return new AlternativeOption(recipe.recipeId(), card.title(), card.coverImageUrl(), card.totalTimeMinutes(),
                recipe.cuisineName(), card.dietType());
    }
}
