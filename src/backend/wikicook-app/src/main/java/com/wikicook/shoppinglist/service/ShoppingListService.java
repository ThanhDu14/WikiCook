package com.wikicook.shoppinglist.service;

import java.math.BigDecimal;
import java.util.HashMap;
import com.wikicook.shoppinglist.port.MealPlanHandoffPort;
import com.wikicook.shoppinglist.domain.ShoppingList;
import com.wikicook.shoppinglist.domain.ShoppingListItem;
import com.wikicook.shoppinglist.domain.ShoppingListItemSource;
import com.wikicook.shoppinglist.domain.ShoppingListStatus;
import com.wikicook.shoppinglist.domain.Unit;
import com.wikicook.shoppinglist.dto.*;
import com.wikicook.shoppinglist.port.RecipeCoverPort;
import com.wikicook.shoppinglist.port.MealSlotPort;
import com.wikicook.shoppinglist.dto.MealSlotDto;
import com.wikicook.shoppinglist.port.RecipeDetailPort;
import com.wikicook.shoppinglist.repository.ImportKeyRepository;
import com.wikicook.shoppinglist.repository.ImportKeyRepository.Operation;
import com.wikicook.shoppinglist.repository.ShoppingListItemRepository;
import com.wikicook.shoppinglist.repository.ShoppingListRepository;
import com.wikicook.shoppinglist.repository.UnitRepository;
import com.wikicook.shoppinglist.repository.UserAislePreferenceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ShoppingListService {

    private static final int MAX_LIST_CAPACITY = 200;

    private static final Map<Long, AisleMeta> AISLE_METADATA = Map.of(
        1L, new AisleMeta("PRODUCE", "Rau củ & Trái cây", 1),
        2L, new AisleMeta("MEAT_SEAFOOD", "Thịt & Thủy hải sản", 2),
        3L, new AisleMeta("DAIRY_EGGS", "Trứng & Sữa", 3),
        4L, new AisleMeta("PANTRY_SPICES", "Gia vị & Đồ khô", 4),
        5L, new AisleMeta("FROZEN", "Đồ đông lạnh", 5),
        6L, new AisleMeta("GENERAL", "Đồ dùng khác", 6)
    );

    private record AisleMeta(String code, String name, int order) {}

    private final ShoppingListRepository shoppingListRepository;
    private final ShoppingListItemRepository shoppingListItemRepository;
    private final UserAislePreferenceRepository userAislePreferenceRepository;
    private final RecipeDetailPort recipeDetailPort;
    private final IngredientAggregationService ingredientAggregationService;
    private final UnitRepository unitRepository;
    private final MealPlanHandoffPort mealPlanHandoffPort;
    private final RecipeCoverPort recipeCoverPort;
    private final MealSlotPort mealSlotPort;
    private final ImportKeyRepository importKeys;

    @Autowired
    public ShoppingListService(ShoppingListRepository shoppingListRepository,
                               ShoppingListItemRepository shoppingListItemRepository,
                               UserAislePreferenceRepository userAislePreferenceRepository,
                               RecipeDetailPort recipeDetailPort,
                               IngredientAggregationService ingredientAggregationService,
                               UnitRepository unitRepository,
                               MealPlanHandoffPort mealPlanHandoffPort,
                               RecipeCoverPort recipeCoverPort,
                               MealSlotPort mealSlotPort,
                               ImportKeyRepository importKeys) {
        this.shoppingListRepository = shoppingListRepository;
        this.shoppingListItemRepository = shoppingListItemRepository;
        this.userAislePreferenceRepository = userAislePreferenceRepository;
        this.recipeDetailPort = recipeDetailPort;
        this.ingredientAggregationService = ingredientAggregationService;
        this.unitRepository = unitRepository;
        this.mealPlanHandoffPort = mealPlanHandoffPort;
        this.recipeCoverPort = recipeCoverPort;
        this.mealSlotPort = mealSlotPort;
        this.importKeys = importKeys;
    }

    public ShoppingListResponse getActiveShoppingList(Long userId) {
        ShoppingList activeList = shoppingListRepository.findByUserIdAndStatus(userId, ShoppingListStatus.ACTIVE)
                .orElseGet(() -> createDefaultActiveList(userId));
        return toShoppingListResponse(activeList);
    }

    public ShoppingListResponse renameActiveShoppingList(Long userId, String title) {
        ShoppingList activeList = shoppingListRepository.findByUserIdAndStatus(userId, ShoppingListStatus.ACTIVE)
                .orElseGet(() -> createDefaultActiveList(userId));
        if (title != null && !title.isBlank()) {
            activeList.setTitle(title.trim());
            activeList = shoppingListRepository.save(activeList);
        }
        return toShoppingListResponse(activeList);
    }

    public ShoppingListResponse createCustomItem(Long userId, CreateCustomItemRequest request) {
        ShoppingList activeList = shoppingListRepository.findByUserIdAndStatus(userId, ShoppingListStatus.ACTIVE)
                .orElseGet(() -> createDefaultActiveList(userId));

        long currentCount = shoppingListItemRepository.countByShoppingListId(activeList.getId());
        if (currentCount == 0 && activeList.getItems() != null) {
            currentCount = activeList.getItems().size();
        }
        if (currentCount >= MAX_LIST_CAPACITY) {
            throw new CapacityExceededException("Shopping list capacity limit of " + MAX_LIST_CAPACITY + " items reached");
        }

        Long aisleId = request.aisleCategoryId() != null ? request.aisleCategoryId() : 6L;
        Long unitId = null;
        if (request.unitName() != null && !request.unitName().isBlank()) {
            String clean = request.unitName().trim();
            unitId = unitRepository.findByCode(clean)
                    .or(() -> unitRepository.findByNameVi(clean))
                    .map(Unit::getId)
                    .orElse(null);
        }
        ShoppingListItem item = new ShoppingListItem(
                activeList,
                request.clientUuid() != null ? request.clientUuid() : UUID.randomUUID(),
                null,
                request.customName().trim(),
                request.quantity(),
                unitId,
                request.unitName(),
                aisleId
        );

        activeList.addItem(item);
        ShoppingList saved = shoppingListRepository.save(activeList);
        return toShoppingListResponse(saved);
    }

    public ShoppingListItemDto updateItemChecked(Long userId, UUID clientUuid, boolean checked) {
        ShoppingListItem item = shoppingListItemRepository.findByClientUuid(clientUuid)
                .filter(found -> found.getShoppingList().getUserId().equals(userId)
                        && found.getShoppingList().getStatus() == ShoppingListStatus.ACTIVE
                        && !found.isCleared())
                .orElseThrow(() -> new ShoppingListNotFoundException("Shopping list item not found"));
        item.setChecked(checked);
        return toItemDto(shoppingListItemRepository.saveAndFlush(item));
    }

    public void deleteItem(Long userId, UUID clientUuid) {
        ShoppingListItem item = shoppingListItemRepository.findByClientUuid(clientUuid)
                .orElseThrow(() -> new ShoppingListNotFoundException("Shopping list item not found with clientUuid: " + clientUuid));

        if (!item.getShoppingList().getUserId().equals(userId)) {
            throw new ShoppingListNotFoundException("Item does not belong to user active list");
        }

        ShoppingList list = item.getShoppingList();
        list.removeItem(item);
        shoppingListItemRepository.delete(item);
    }

    public ShoppingListResponse archiveActiveShoppingList(Long userId) {
        Optional<ShoppingList> activeOpt = shoppingListRepository.findByUserIdAndStatus(userId, ShoppingListStatus.ACTIVE);
        if (activeOpt.isPresent()) {
            ShoppingList activeList = activeOpt.get();
            activeList.setStatus(ShoppingListStatus.ARCHIVED);
            activeList.setArchivedAt(Instant.now());
            shoppingListRepository.saveAndFlush(activeList);
        }

        ShoppingList newActive = createDefaultActiveList(userId);
        return toShoppingListResponse(newActive);
    }

    public void deleteArchivedList(Long userId, Long listId) {
        ShoppingList list = shoppingListRepository.findByIdAndUserId(listId, userId)
                .orElseThrow(() -> new ShoppingListNotFoundException("Shopping list not found with ID: " + listId));
        if (list.getStatus() != ShoppingListStatus.ARCHIVED) {
            throw new ShoppingListNotFoundException("Only archived shopping lists can be deleted");
        }
        shoppingListRepository.delete(list);
    }

    @Transactional(readOnly = true)
    public List<ShoppingListResponse> getArchivedLists(Long userId) {
        return shoppingListRepository.findByUserIdAndStatusOrderByArchivedAtDesc(userId, ShoppingListStatus.ARCHIVED)
                .stream()
                .map(this::toShoppingListResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ShoppingListResponse getShoppingListById(Long userId, Long listId) {
        ShoppingList list = shoppingListRepository.findByIdAndUserId(listId, userId)
                .orElseThrow(() -> new ShoppingListNotFoundException("Shopping list not found with ID: " + listId));
        return toShoppingListResponse(list);
    }

    public ShoppingListResponse restoreArchivedList(Long userId, Long listId) {
        ShoppingList archived = shoppingListRepository.findByIdAndUserId(listId, userId)
                .orElseThrow(() -> new ShoppingListNotFoundException("Shopping list not found with ID: " + listId));

        Optional<ShoppingList> currentActiveOpt = shoppingListRepository.findByUserIdAndStatus(userId, ShoppingListStatus.ACTIVE);
        if (currentActiveOpt.isPresent()) {
            ShoppingList currentActive = currentActiveOpt.get();
            if (!currentActive.getId().equals(listId)) {
                currentActive.setStatus(ShoppingListStatus.ARCHIVED);
                currentActive.setArchivedAt(Instant.now());
                shoppingListRepository.saveAndFlush(currentActive);
            }
        }

        archived.setStatus(ShoppingListStatus.ACTIVE);
        archived.setArchivedAt(null);

        if (archived.getItems() != null) {
            for (ShoppingListItem item : archived.getItems()) {
                item.setChecked(false);
                item.setCleared(false);
                item.setClearedAt(null);
            }
        }

        ShoppingList saved = shoppingListRepository.save(archived);
        return toShoppingListResponse(saved);
    }

    /**
     * Fills the active list with the ingredients of every available dish of a week (US2 FR-004, SC-004): each dish
     * scaled to its servings (or the override sent for it), identical ingredients summed, every contribution kept as a
     * provenance row with its {@code mealPlanItemId}. One transaction: a capacity overflow leaves the list unchanged.
     */
    public ShoppingListResponse importMealPlan(Long userId, ImportMealPlanRequest request) {
        return importMealPlan(userId, request, null);
    }

    /**
     * As {@link #importMealPlan(Long, ImportMealPlanRequest)}, deduplicated by {@code idempotencyKey} when there is
     * one: a replay of a key this user already used for a meal-plan import imports nothing and answers with the list
     * the first request filled (contracts/openapi.yaml, integration.md 3.2).
     */
    public ShoppingListResponse importMealPlan(Long userId, ImportMealPlanRequest request, UUID idempotencyKey) {
        Optional<ShoppingListResponse> replay = replay(userId, Operation.MEAL_PLAN, idempotencyKey);
        if (replay.isPresent()) {
            return replay.get();
        }
        MealPlanHandoffPort.MealPlanHandoffDto plan = mealPlanHandoffPort
                .getMealPlanForShoppingList(userId, request.weekStart())
                .filter(p -> !p.items().isEmpty())
                .orElseThrow(() -> new EmptyMealPlanException("Thực đơn tuần này chưa có món nào để đi chợ."));

        ShoppingList activeList = shoppingListRepository.findByUserIdAndStatus(userId, ShoppingListStatus.ACTIVE)
                .orElseGet(() -> createDefaultActiveList(userId));
        if (request.mode() == ImportMealPlanRequest.Mode.ARCHIVE_AND_NEW
                && activeList.getItems() != null && !activeList.getItems().isEmpty()) {
            activeList.setStatus(ShoppingListStatus.ARCHIVED);
            activeList.setArchivedAt(Instant.now());
            shoppingListRepository.saveAndFlush(activeList);
            activeList = createDefaultActiveList(userId);
        }

        Map<Long, BigDecimal> overrides = new HashMap<>();
        if (request.servingOverrides() != null) {
            request.servingOverrides().forEach(o -> overrides.put(o.mealPlanItemId(), o.targetServings()));
        }
        Set<Long> excluded = request.excludedIngredientIds() != null
                ? new HashSet<>(request.excludedIngredientIds()) : Collections.emptySet();

        for (MealPlanHandoffPort.MealPlanItemHandoffDto dish : plan.items()) {
            RecipeDetailPort.RecipeImportDto recipe = new RecipeDetailPort.RecipeImportDto(
                    dish.recipeId(), dish.recipeTitle(), dish.recipeBaseServings(), dish.rawIngredients());
            BigDecimal servings = overrides.getOrDefault(dish.mealPlanItemId(), dish.effectiveServings());
            ingredientAggregationService.aggregateRecipe(activeList, recipe, servings, excluded, dish.mealPlanItemId());
        }

        ShoppingList saved = shoppingListRepository.save(activeList);
        completeKey(userId, Operation.MEAL_PLAN, idempotencyKey, saved);
        return toShoppingListResponse(saved);
    }

    /**
     * The dishes and ingredients {@link #importMealPlan} would use for this week, unscaled, for the pre-import review
     * (Q10). Same handoff as the import, so the preview never shows a dish or ingredient the import leaves out.
     */
    @Transactional(readOnly = true)
    public MealPlanImportPreviewDto previewMealPlan(Long userId, LocalDate weekStart) {
        MealPlanHandoffPort.MealPlanHandoffDto plan = mealPlanHandoffPort.getMealPlanForShoppingList(userId, weekStart)
                .filter(p -> !p.items().isEmpty())
                .orElseThrow(() -> new EmptyMealPlanException("Thực đơn tuần này chưa có món nào để đi chợ."));
        List<MealPlanImportPreviewDto.Dish> dishes = plan.items().stream()
                .map(dish -> new MealPlanImportPreviewDto.Dish(dish.mealPlanItemId(), dish.recipeId(),
                        dish.recipeTitle(), dish.recipeBaseServings(), dish.effectiveServings(),
                        dish.rawIngredients().stream()
                                .map(i -> new MealPlanImportPreviewDto.Ingredient(i.ingredientId(),
                                        i.ingredientName(), i.rawQuantity(), i.unitName()))
                                .toList()))
                .toList();
        return new MealPlanImportPreviewDto(plan.weekStart(), plan.skippedUnavailable(), dishes);
    }

    public ShoppingListResponse importRecipeIngredients(Long userId, ImportRecipeRequest request) {
        return importRecipeIngredients(userId, request, null);
    }

    /** As {@link #importRecipeIngredients(Long, ImportRecipeRequest)}, deduplicated by {@code idempotencyKey} (3.1). */
    public ShoppingListResponse importRecipeIngredients(Long userId, ImportRecipeRequest request, UUID idempotencyKey) {
        Optional<ShoppingListResponse> replay = replay(userId, Operation.RECIPE, idempotencyKey);
        if (replay.isPresent()) {
            return replay.get();
        }
        ShoppingList activeList = shoppingListRepository.findByUserIdAndStatus(userId, ShoppingListStatus.ACTIVE)
                .orElseGet(() -> createDefaultActiveList(userId));

        if (recipeDetailPort == null) {
            throw new IllegalStateException("RecipeDetailPort is not available");
        }

        RecipeDetailPort.RecipeImportDto recipe = recipeDetailPort.getRecipeForImport(request.recipeId())
                .orElseThrow(() -> new ShoppingListNotFoundException("Recipe not found with ID: " + request.recipeId()));

        Set<Long> excluded = request.excludedIngredientIds() != null ?
                new HashSet<>(request.excludedIngredientIds()) : Collections.emptySet();

        ingredientAggregationService.aggregateRecipe(
                activeList,
                recipe,
                request.targetServings(),
                excluded
        );

        ShoppingList saved = shoppingListRepository.save(activeList);
        completeKey(userId, Operation.RECIPE, idempotencyKey, saved);
        return toShoppingListResponse(saved);
    }

    /**
     * Claims the key in the import's transaction. Empty when there is no key or this request is its first use (then
     * the caller imports); otherwise the list the first request filled, so the replay changes nothing.
     */
    private Optional<ShoppingListResponse> replay(Long userId, Operation operation, UUID key) {
        if (key == null || importKeys.claim(userId, operation, key)) {
            return Optional.empty();
        }
        ShoppingList list = importKeys.findListId(userId, operation, key)
                .flatMap(id -> shoppingListRepository.findByIdAndUserId(id, userId))
                .or(() -> shoppingListRepository.findByUserIdAndStatus(userId, ShoppingListStatus.ACTIVE))
                .orElseGet(() -> createDefaultActiveList(userId));
        return Optional.of(toShoppingListResponse(list));
    }

    private void completeKey(Long userId, Operation operation, UUID key, ShoppingList saved) {
        if (key != null) {
            importKeys.complete(userId, operation, key, saved.getId());
        }
    }

    @Transactional(readOnly = true)
    public List<ItemProvenanceDto> getItemProvenance(Long userId, UUID clientUuid) {
        ShoppingListItem item = shoppingListItemRepository.findByClientUuid(clientUuid)
                .orElseThrow(() -> new ShoppingListNotFoundException("Shopping list item not found with clientUuid: " + clientUuid));

        if (!item.getShoppingList().getUserId().equals(userId)) {
            throw new ShoppingListNotFoundException("Item does not belong to user");
        }

        if (item.getSources() == null) {
            return Collections.emptyList();
        }

        return item.getSources().stream()
                .map(s -> new ItemProvenanceDto(
                        s.getId(),
                        s.getRecipeId(),
                        s.getMealPlanItemId(),
                        s.getRecipeTitleSnapshot(),
                        s.getContributedQuantity(),
                        resolveUnitName(s.getUnitId(), s.getUnitName()), s.getScaledServings()
                ))
                .collect(Collectors.toList());
    }

    private ShoppingList createDefaultActiveList(Long userId) {
        String dateSuffix = DateTimeFormatter.ofPattern("dd/MM").format(LocalDate.now());
        ShoppingList list = new ShoppingList(userId, "Danh sách mua sắm " + dateSuffix);
        return shoppingListRepository.save(list);
    }

    private ShoppingListResponse toShoppingListResponse(ShoppingList list) {
        if (list == null) {
            return null;
        }
        List<ShoppingListItem> items = list.getItems() != null ? list.getItems() : Collections.emptyList();
        int totalItems = (int) items.stream().filter(i -> !i.isCleared()).count();
        int checkedItems = (int) items.stream().filter(i -> i.isChecked() && !i.isCleared()).count();
        int clearedItems = (int) items.stream().filter(ShoppingListItem::isCleared).count();

        Map<Long, List<ShoppingListItem>> itemsByAisle = items.stream()
                .filter(i -> !i.isCleared())
                .collect(Collectors.groupingBy(ShoppingListItem::getAisleCategoryId));

        List<AisleGroupDto> aisleGroups = new ArrayList<>();
        AISLE_METADATA.entrySet().stream()
                .sorted(Comparator.comparingInt(e -> e.getValue().order()))
                .forEach(entry -> {
                    Long aisleId = entry.getKey();
                    AisleMeta meta = entry.getValue();
                    List<ShoppingListItem> aisleItems = itemsByAisle.getOrDefault(aisleId, Collections.emptyList());
                    if (!aisleItems.isEmpty()) {
                        List<ShoppingListItemDto> itemDtos = aisleItems.stream()
                                .map(this::toItemDto)
                                .collect(Collectors.toList());
                        aisleGroups.add(new AisleGroupDto(aisleId, meta.code(), meta.name(), meta.order(), itemDtos));
                    }
                });

        return new ShoppingListResponse(
                list.getId(),
                list.getTitle(),
                list.getStatus() != null ? list.getStatus().name() : "ACTIVE",
                totalItems,
                checkedItems,
                clearedItems,
                aisleGroups,
                recipeCovers(items),
                mealSlots(items),
                list.getCreatedAt(),
                list.getArchivedAt()
        );
    }

    private Map<Long, String> recipeCovers(List<ShoppingListItem> items) {
        Set<Long> recipeIds = items.stream()
                .filter(i -> !i.isCleared() && i.getSources() != null)
                .flatMap(i -> i.getSources().stream())
                .map(ShoppingListItemSource::getRecipeId)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toSet());
        // null in unit tests that build the service with mocks only
        return recipeCoverPort == null || recipeIds.isEmpty() ? Map.of() : recipeCoverPort.findCovers(recipeIds);
    }

    private Map<Long, MealSlotDto> mealSlots(List<ShoppingListItem> items) {
        Set<Long> ids = items.stream()
                .filter(i -> !i.isCleared() && i.getSources() != null)
                .flatMap(i -> i.getSources().stream())
                .map(ShoppingListItemSource::getMealPlanItemId)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toSet());
        // null in unit tests that build the service with mocks only
        return mealSlotPort == null || ids.isEmpty() ? Map.of() : mealSlotPort.findSlots(ids);
    }

    private String resolveUnitName(Long unitId, String transientName) {
        if (transientName != null && !transientName.isBlank()) {
            return transientName;
        }
        if (unitId != null) {
            return unitRepository.findById(unitId)
                    .map(u -> u.getNameVi() != null ? u.getNameVi() : u.getCode())
                    .orElse(null);
        }
        return null;
    }

    private ShoppingListItemDto toItemDto(ShoppingListItem item) {
        String displayName = item.getCustomName() != null ? item.getCustomName() : "Nguyên liệu #" + item.getIngredientId();
        String resolvedUnit = resolveUnitName(item.getUnitId(), item.getUnitName());

        List<ItemProvenanceDto> provenanceDtos = Collections.emptyList();
        if (item.getSources() != null && !item.getSources().isEmpty()) {
            provenanceDtos = item.getSources().stream()
                    .map(s -> new ItemProvenanceDto(
                            s.getId(),
                            s.getRecipeId(),
                            s.getMealPlanItemId(),
                            s.getRecipeTitleSnapshot(),
                            s.getContributedQuantity(),
                            resolveUnitName(s.getUnitId(), s.getUnitName()), s.getScaledServings()
                    ))
                    .collect(Collectors.toList());
        }

        return new ShoppingListItemDto(
                item.getClientUuid(),
                item.getIngredientId(),
                displayName,
                item.getQuantity(),
                resolvedUnit,
                item.getQuantity(),
                resolvedUnit,
                item.getAisleCategoryId(),
                item.isChecked(),
                item.isCleared(),
                item.isManuallyEdited(),
                provenanceDtos.size(),
                provenanceDtos
        );
    }
}
