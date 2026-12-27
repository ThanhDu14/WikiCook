package com.wikicook.aiplanner.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.ai.embedding.EmbeddingClient;
import com.wikicook.ai.quota.AiQuotaService;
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
import com.wikicook.aiplanner.service.SlotReranker.Context;
import com.wikicook.aiplanner.service.SlotReranker.Ranked;
import com.wikicook.aiplanner.service.SlotReranker.WeekDish;
import com.wikicook.mealplan.api.PlannedItem;
import com.wikicook.mealplan.domain.Meal;
import com.wikicook.mealplan.service.WeekCalendar;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * "Gợi ý cho bạn" of one slot (US7, FR-033 – FR-041, research R15): the meal's recipes allowed by the constraints of
 * the open draft (or the saved profile), without the week's dishes, ranked by {@link SlotReranker}. Reads the
 * database only: no LLM, no embedding API, not counted and not written to {@code ai_requests}.
 */
@Service
public class SuggestionService {

    /** openapi {@code SuggestionList.items.maxItems} */
    static final int MAX_ITEMS = 5;
    /** FR-038: past this the list is hidden rather than late */
    static final Duration TIMEOUT = Duration.ofMillis(2_500);

    private static final Logger log = LoggerFactory.getLogger(SuggestionService.class);
    private static final Executor EXECUTOR = Executors.newVirtualThreadPerTaskExecutor();

    private final GenerationOptionsService options;
    private final EligibleRecipeQuery eligibleQuery;
    private final RerankFeatureQuery features;
    private final RecipeCardQuery cards;
    private final TasteProfileQuery taste;
    private final SlotReranker reranker;
    private final AiQuotaService quota;
    private final EmbeddingClient embeddingClient;
    private final ObjectMapper json;
    private final int poolSize;
    private final Clock clock;
    private final Duration timeout;

    @Autowired
    public SuggestionService(GenerationOptionsService options, EligibleRecipeQuery eligibleQuery,
                             RerankFeatureQuery features, RecipeCardQuery cards, TasteProfileQuery taste,
                             SlotReranker reranker, AiQuotaService quota, EmbeddingClient embeddingClient,
                             ObjectMapper json, AiPlannerProperties properties, Clock clock) {
        this(options, eligibleQuery, features, cards, taste, reranker, quota, embeddingClient, json, properties,
                clock, TIMEOUT);
    }

    SuggestionService(GenerationOptionsService options, EligibleRecipeQuery eligibleQuery,
                      RerankFeatureQuery features, RecipeCardQuery cards, TasteProfileQuery taste,
                      SlotReranker reranker, AiQuotaService quota, EmbeddingClient embeddingClient,
                      ObjectMapper json, AiPlannerProperties properties, Clock clock, Duration timeout) {
        this.options = options;
        this.eligibleQuery = eligibleQuery;
        this.features = features;
        this.cards = cards;
        this.taste = taste;
        this.reranker = reranker;
        this.quota = quota;
        this.embeddingClient = embeddingClient;
        this.json = json;
        this.poolSize = properties.suggestions().poolSize();
        this.clock = clock;
        this.timeout = timeout;
    }

    /**
     * @param exclude   recipes of the open draft, treated as planned
     * @param requestId the open draft's generation; only the user's own is found (FR-040)
     * @param replacing the dish being replaced, ranked against (FR-041)
     * @throws SuggestionsUnavailableException past {@link #TIMEOUT} or when the database fails (FR-038)
     */
    public SuggestionList suggest(long userId, LocalDate weekStart, DayOfWeek day, Meal meal, Set<Long> exclude,
                                  UUID requestId, Long replacing) {
        CompletableFuture<SuggestionList> work = CompletableFuture.supplyAsync(
                () -> compute(userId, weekStart, day, meal, exclude, requestId, replacing), EXECUTOR);
        try {
            return work.get(timeout.toMillis(), TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            work.cancel(true);
            log.warn("Suggestions took longer than {} ms", timeout.toMillis());
            throw new SuggestionsUnavailableException();
        } catch (ExecutionException e) {
            log.warn("Suggestions could not be computed: {}", e.getCause().toString());
            throw new SuggestionsUnavailableException();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SuggestionsUnavailableException();
        }
    }

    private SuggestionList compute(long userId, LocalDate weekStart, DayOfWeek day, Meal meal, Set<Long> exclude,
                                   UUID requestId, Long replacing) {
        GenerationConstraints constraints = constraints(userId, requestId);
        List<PlannedItem> planned = options.plannedItems(userId, weekStart);
        Set<Long> taken = new HashSet<>(exclude);
        planned.forEach(item -> taken.add(item.recipeId()));
        if (replacing != null) {
            taken.add(replacing);
        }
        List<Long> eligible = eligibleQuery.eligibleByMeal(Set.of(meal), constraints.restrictions(),
                        constraints.maxCookTimeMinutes())
                .getOrDefault(meal, List.of()).stream()
                .filter(id -> !taken.contains(id))
                .toList();
        if (eligible.isEmpty()) {
            return new SuggestionList(List.of());
        }

        String model = embeddingClient.model();
        Set<Long> weekIds = new HashSet<>();
        planned.forEach(item -> weekIds.add(item.recipeId()));
        if (replacing != null) {
            weekIds.add(replacing);
        }
        Map<Long, RankedRecipe> byId = features.features(weekIds, model);
        List<WeekDish> week = new ArrayList<>();
        for (PlannedItem item : planned) {
            RankedRecipe recipe = byId.get(item.recipeId());
            if (recipe != null) {
                week.add(new WeekDish(item.day(), item.meal(), recipe));
            }
        }
        RankedRecipe avoid = replacing == null ? null : byId.get(replacing);
        float[] tasteVector = taste.tasteVector(userId).orElse(null);
        Set<Long> preferred = constraints.preferredCuisineIds();

        List<RankedRecipe> pool = features.pools(eligible, preferred, tasteVector, model, poolSize,
                seed(userId, weekStart, meal), Set.of(day)).get(day);
        List<Ranked> best = reranker.rank(pool, new Context(day, week, avoid, preferred, tasteVector), MAX_ITEMS);
        Map<Long, RecipeCard> cardsById = cards.cards(best.stream().map(r -> r.recipe().recipeId()).toList());
        List<Suggestion> items = new ArrayList<>();
        for (Ranked ranked : best) {
            RecipeCard card = cardsById.get(ranked.recipe().recipeId());
            if (card != null) {
                items.add(suggestion(meal, ranked, card));
            }
        }
        return new SuggestionList(List.copyOf(items));
    }

    /**
     * Another list per user, week and meal, and a new one each day the user comes back; the same slot keeps its list
     * all day, so a dish just seen does not vanish. The day of the slot takes its share of it in {@code pools}.
     */
    private long seed(long userId, LocalDate weekStart, Meal meal) {
        return Objects.hash(userId, weekStart.toEpochDay(), meal.ordinal(), WeekCalendar.today(clock).toEpochDay());
    }

    /** The open draft's constraints when the generation is the user's; otherwise the saved profile (FR-040). */
    private GenerationConstraints constraints(long userId, UUID requestId) {
        if (requestId != null) {
            String stored = quota.constraintsOf(userId, requestId).orElse(null);
            if (stored != null) {
                try {
                    return json.readValue(stored, GenerationConstraints.class);
                } catch (JsonProcessingException e) {
                    log.warn("Constraints of generation {} are unreadable, using the profile", requestId);
                }
            }
        }
        return GenerationOptionsService.defaults(options.profile(userId));
    }

    private static Suggestion suggestion(Meal meal, Ranked ranked, RecipeCard card) {
        RankedRecipe recipe = ranked.recipe();
        List<String> parts = new ArrayList<>();
        parts.add(mealLabel(meal));
        if (recipe.cuisineName() != null) {
            parts.add(recipe.cuisineName());
        }
        if (card.totalTimeMinutes() != null) {
            parts.add(card.totalTimeMinutes() + " phút");
        }
        if (ranked.sharedIngredientName() != null) {
            parts.add("dùng chung " + ranked.sharedIngredientName() + " với " + dayLabel(ranked.sharedWithDay()));
        }
        return new Suggestion(recipe.recipeId(), card.title(), card.coverImageUrl(), card.totalTimeMinutes(),
                recipe.cuisineName(), String.join(" · ", parts), ranked.sharedIngredientName(),
                ranked.sharedWithDay());
    }

    private static String mealLabel(Meal meal) {
        return switch (meal) {
            case BREAKFAST -> "Món sáng";
            case LUNCH -> "Món trưa";
            case DINNER -> "Món tối";
        };
    }

    private static String dayLabel(DayOfWeek day) {
        return switch (day) {
            case MONDAY -> "Thứ Hai";
            case TUESDAY -> "Thứ Ba";
            case WEDNESDAY -> "Thứ Tư";
            case THURSDAY -> "Thứ Năm";
            case FRIDAY -> "Thứ Sáu";
            case SATURDAY -> "Thứ Bảy";
            case SUNDAY -> "Chủ nhật";
        };
    }
}
