package com.wikicook.aiplanner.service;

import com.wikicook.ai.embedding.EmbeddingClient;
import com.wikicook.aiplanner.config.AiPlannerProperties;
import com.wikicook.aiplanner.domain.Candidate;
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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.springframework.stereotype.Component;

/**
 * The ranked alternatives sent with a draft (FR-039, research R15): for each filled or "Chọn món" meal, the
 * candidates of the same generation (so within its constraints) that are not in the draft nor planned, ranked by
 * {@link SlotReranker} against the dish in the meal. Reads the database only; never calls a provider.
 */
@Component
public class DraftAlternativesBuilder {

    private final SlotReranker reranker;
    private final RerankFeatureQuery features;
    private final RecipeCardQuery cards;
    private final TasteProfileQuery taste;
    private final EmbeddingClient embeddingClient;
    private final int perSlot;

    public DraftAlternativesBuilder(SlotReranker reranker, RerankFeatureQuery features, RecipeCardQuery cards,
                                    TasteProfileQuery taste, EmbeddingClient embeddingClient,
                                    AiPlannerProperties properties) {
        this.reranker = reranker;
        this.features = features;
        this.cards = cards;
        this.taste = taste;
        this.embeddingClient = embeddingClient;
        this.perSlot = properties.suggestions().alternativesPerSlot();
    }

    /**
     * @param picks      the draft: recipe per filled meal
     * @param chooseSlots meals left for the user
     * @param candidates the generation's candidates per meal
     * @param planned    dishes already in the week
     * @return alternatives per meal, in day → meal order
     */
    public List<SlotAlternatives> build(long userId, Map<SlotKey, Long> picks, List<SlotKey> chooseSlots,
                                        Map<Meal, List<Candidate>> candidates, List<PlannedItem> planned,
                                        Set<Long> preferredCuisineIds) {
        Set<SlotKey> slots = new TreeSet<>(picks.keySet());
        slots.addAll(chooseSlots);
        if (slots.isEmpty()) {
            return List.of();
        }
        Set<Long> taken = new HashSet<>(picks.values());
        planned.forEach(item -> taken.add(item.recipeId()));
        Set<Long> ids = new HashSet<>(taken);
        for (SlotKey slot : slots) {
            candidates.getOrDefault(slot.meal(), List.of()).forEach(c -> ids.add(c.recipeId()));
        }
        // one read for the whole draft: features of every candidate and of every dish of the week
        Map<Long, RankedRecipe> byId = features.features(ids, embeddingClient.model());
        float[] tasteVector = taste.tasteVector(userId).orElse(null);

        List<WeekDish> week = new ArrayList<>();
        picks.forEach((slot, id) -> addDish(week, byId, slot, id));
        planned.forEach(item -> addDish(week, byId, new SlotKey(item.day(), item.meal()), item.recipeId()));

        Map<SlotKey, List<Ranked>> ranked = new LinkedHashMap<>();
        Set<Long> shown = new HashSet<>();
        for (SlotKey slot : slots) {
            List<RankedRecipe> pool = candidates.getOrDefault(slot.meal(), List.of()).stream()
                    .map(Candidate::recipeId)
                    .filter(id -> !taken.contains(id))
                    .map(byId::get)
                    .filter(java.util.Objects::nonNull)
                    .toList();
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
