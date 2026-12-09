package com.wikicook.shoppinglist.service;

import com.wikicook.shoppinglist.domain.ShoppingList;
import com.wikicook.shoppinglist.domain.ShoppingListItem;
import com.wikicook.shoppinglist.domain.ShoppingListItemSource;
import com.wikicook.shoppinglist.domain.Unit;
import com.wikicook.shoppinglist.port.RecipeDetailPort.RecipeImportDto;
import com.wikicook.shoppinglist.port.RecipeDetailPort.RecipeIngredientImportDto;
import com.wikicook.shoppinglist.repository.UnitRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Domain service implementing recipe ingredient scaling, unit conversion, and deduplication (US2 FR-006 to FR-009).
 */
@Service
public class IngredientAggregationService {

    private static final int MAX_LIST_CAPACITY = 200;

    private final UnitConversionService unitConversionService;
    private final UnitRepository unitRepository;

    public IngredientAggregationService(UnitConversionService unitConversionService, UnitRepository unitRepository) {
        this.unitConversionService = unitConversionService;
        this.unitRepository = unitRepository;
    }

    public void aggregateRecipe(
            ShoppingList activeList,
            RecipeImportDto recipe,
            BigDecimal targetServings,
            Set<Long> excludedIngredientIds
    ) {
        aggregateRecipe(activeList, recipe, targetServings, excludedIngredientIds, null);
    }

    /**
     * Adds the scaled ingredients of one recipe to the list. {@code mealPlanItemId} is the planner dish they came from
     * (030), kept on each provenance row; {@code null} for a standalone recipe. An ingredient without a quantity
     * ("vừa đủ") stays without one: it is listed once and its sources are recorded, nothing is summed.
     */
    public void aggregateRecipe(
            ShoppingList activeList,
            RecipeImportDto recipe,
            BigDecimal targetServings,
            Set<Long> excludedIngredientIds,
            Long mealPlanItemId
    ) {
        if (targetServings == null || targetServings.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Target servings must be positive");
        }

        if (activeList == null || recipe == null) {
            return;
        }

        if (recipe.ingredients() == null) {
            return;
        }

        BigDecimal baseServings = recipe.baseServings() != null && recipe.baseServings().compareTo(BigDecimal.ZERO) > 0 ?
                recipe.baseServings() : BigDecimal.ONE;
        BigDecimal servings = targetServings;

        BigDecimal multiplier = servings.divide(baseServings, 4, RoundingMode.HALF_UP);
        Set<Long> excluded = excludedIngredientIds != null ? excludedIngredientIds : Set.of();

        for (RecipeIngredientImportDto ingredient : recipe.ingredients()) {
            if (ingredient.ingredientId() != null && excluded.contains(ingredient.ingredientId())) {
                continue;
            }

            BigDecimal scaledQty = ingredient.rawQuantity() != null ? ingredient.rawQuantity().multiply(multiplier) : null;

            // Match existing item with same ingredientId and compatible unit
            Optional<ShoppingListItem> matchedItemOpt = activeList.getItems().stream()
                    .filter(item -> item.getIngredientId() != null
                            && item.getIngredientId().equals(ingredient.ingredientId())
                            && isUnitCompatible(item, ingredient))
                    .findFirst();

            if (matchedItemOpt.isPresent()) {
                ShoppingListItem existingItem = matchedItemOpt.get();
                Optional<BigDecimal> exactDiscreteTotal = exactDiscreteTotal(existingItem, ingredient, scaledQty);
                if (exactDiscreteTotal.isPresent()) {
                    UnitQuantityResult normalized = normalizeQuantityAndUnit(exactDiscreteTotal.get(),
                            existingItem.getUnitId(), existingItem.getUnitName());
                    existingItem.setQuantity(normalized.quantity());
                } else if (scaledQty != null && existingItem.getQuantity() != null) {
                    UnitQuantityResult sumResult = sumQuantities(existingItem, ingredient, scaledQty);
                    existingItem.setQuantity(sumResult.quantity());
                    existingItem.setUnitId(sumResult.unitId());
                    existingItem.setUnitName(sumResult.unitName());
                } else if (scaledQty != null) {
                    UnitQuantityResult normalized = normalizeQuantityAndUnit(scaledQty, ingredient.unitId(), ingredient.unitName());
                    existingItem.setQuantity(normalized.quantity());
                    existingItem.setUnitId(normalized.unitId());
                    existingItem.setUnitName(normalized.unitName());
                }

                // FR-016: uncheck purchased item if additional quantity is merged
                existingItem.setChecked(false);
                if (existingItem.isCleared()) {
                    existingItem.setCleared(false);
                    existingItem.setClearedAt(null);
                }

                // Add provenance snapshot
                ShoppingListItemSource source = new ShoppingListItemSource(
                        existingItem,
                        recipe.recipeId(),
                        mealPlanItemId,
                        recipe.title(),
                        scaledQty,
                        ingredient.unitId(),
                        ingredient.unitName(),
                        servings.intValue()
                );
                existingItem.addSource(source);
            } else {
                // Enforce capacity check before adding new distinct item
                if (activeList.getItems().size() >= MAX_LIST_CAPACITY) {
                    throw new CapacityExceededException("Shopping list capacity limit of " + MAX_LIST_CAPACITY + " items reached");
                }

                UnitQuantityResult normalized = normalizeQuantityAndUnit(scaledQty, ingredient.unitId(), ingredient.unitName());
                Long aisleId = resolveAisleCategoryId(ingredient.defaultAisleCode(), ingredient.defaultAisleCategoryId());

                ShoppingListItem newItem = new ShoppingListItem(
                        activeList,
                        UUID.randomUUID(),
                        ingredient.ingredientId(),
                        ingredient.ingredientName(),
                        normalized.quantity(),
                        normalized.unitId(),
                        normalized.unitName(),
                        aisleId
                );

                ShoppingListItemSource source = new ShoppingListItemSource(
                        newItem,
                        recipe.recipeId(),
                        mealPlanItemId,
                        recipe.title(),
                        scaledQty,
                        ingredient.unitId(),
                        ingredient.unitName(),
                        servings.intValue()
                );
                newItem.addSource(source);

                activeList.addItem(newItem);
            }
        }
    }

    /**
     * FR-007: a countable unit is rounded up once, on the total, not per dish: two dishes of half an egg each need one
     * egg, not two. The stored quantity is already rounded, so the exact total is summed again from the provenance rows,
     * which keep each dish's unrounded amount. Empty when that does not apply (not a countable unit, a quantity the user
     * typed, a source without an amount or in another unit); the caller then adds to the stored quantity as before.
     */
    private Optional<BigDecimal> exactDiscreteTotal(ShoppingListItem item, RecipeIngredientImportDto ingredient,
            BigDecimal scaledQty) {
        String unit = item.getUnitName() != null ? item.getUnitName() : getUnitNameForId(item.getUnitId());
        String incoming = ingredient.unitName() != null ? ingredient.unitName() : getUnitNameForId(ingredient.unitId());
        if (scaledQty == null || item.isManuallyEdited() || item.getSources().isEmpty()
                || !unitConversionService.isDiscreteUnit(unit) || !unit.trim().equalsIgnoreCase(incoming.trim())) {
            return Optional.empty();
        }
        BigDecimal total = scaledQty;
        for (ShoppingListItemSource source : item.getSources()) {
            String sourceUnit = source.getUnitName() != null ? source.getUnitName() : getUnitNameForId(source.getUnitId());
            if (source.getContributedQuantity() == null || sourceUnit == null
                    || !unit.trim().equalsIgnoreCase(sourceUnit.trim())) {
                return Optional.empty();
            }
            total = total.add(source.getContributedQuantity());
        }
        return Optional.of(total);
    }

    private boolean isUnitCompatible(ShoppingListItem item, RecipeIngredientImportDto ingredient) {
        Long u1 = item.getUnitId();
        Long u2 = ingredient.unitId();
        if (u1 != null && u2 != null && u1.equals(u2)) {
            return true;
        }
        String n1 = item.getUnitName() != null ? item.getUnitName() : getUnitNameForId(u1);
        String n2 = ingredient.unitName() != null ? ingredient.unitName() : getUnitNameForId(u2);
        return unitConversionService.areUnitsCompatible(n1, n2);
    }

    private record UnitQuantityResult(BigDecimal quantity, Long unitId, String unitName) {}

    private UnitQuantityResult sumQuantities(
            ShoppingListItem item,
            RecipeIngredientImportDto ingredient,
            BigDecimal scaledQty
    ) {
        String u1Name = item.getUnitName() != null ? item.getUnitName() : getUnitNameForId(item.getUnitId());
        String u2Name = ingredient.unitName() != null ? ingredient.unitName() : getUnitNameForId(ingredient.unitId());

        UnitConversionService.ConvertedQuantity converted = unitConversionService.sumAndNormalize(
                item.getQuantity(), u1Name, scaledQty, u2Name
        );

        Long fallbackId = ingredient.unitId() != null ? ingredient.unitId() : item.getUnitId();
        Long resolvedUnitId = getUnitIdForName(converted.unitName(), fallbackId);

        return new UnitQuantityResult(converted.quantity(), resolvedUnitId, converted.unitName());
    }

    private UnitQuantityResult normalizeQuantityAndUnit(BigDecimal qty, Long unitId, String rawUnit) {
        String unitName = rawUnit != null ? rawUnit : getUnitNameForId(unitId);
        UnitConversionService.ConvertedQuantity converted = unitConversionService.normalizeQuantityAndUnit(qty, unitName);
        Long resolvedUnitId = getUnitIdForName(converted.unitName(), unitId);
        return new UnitQuantityResult(converted.quantity(), resolvedUnitId, converted.unitName());
    }

    private String getUnitNameForId(Long id) {
        if (id == null) return null;
        return unitRepository.findById(id)
                .map(u -> u.getNameVi() != null ? u.getNameVi() : u.getCode())
                .orElse(null);
    }

    private Long getUnitIdForName(String name, Long fallbackId) {
        if (name == null || name.isBlank()) return fallbackId;
        String clean = name.trim();
        // No conversion happened: the unit is still the one the caller sent, keep its id
        if (fallbackId != null && clean.equalsIgnoreCase(getUnitNameForIdSafe(fallbackId))) {
            return fallbackId;
        }
        try {
            return unitRepository.findByCode(clean)
                    .or(() -> unitRepository.findByNameVi(clean))
                    .map(Unit::getId)
                    .orElse(fallbackId);
        } catch (org.springframework.dao.IncorrectResultSizeDataAccessException e) {
            return fallbackId; // several units share this name: keep the caller's
        }
    }

    private String getUnitNameForIdSafe(Long id) {
        try {
            return getUnitNameForId(id);
        } catch (RuntimeException e) {
            return null;
        }
    }

    // Precedence: defaultAisleCode -> defaultAisleCategoryId -> 6L (GENERAL fallback).
    // Note: AISLE_CODE_TO_ID provides reverse lookup mapped to V402 seed lookups until
    // a full AisleCategoryRepository is introduced by catalog module 060.
    private static final Map<String, Long> AISLE_CODE_TO_ID = Map.of(
            "PRODUCE", 1L,
            "MEAT_SEAFOOD", 2L,
            "DAIRY_EGGS", 3L,
            "PANTRY_SPICES", 4L,
            "FROZEN", 5L,
            "GENERAL", 6L
    );

    public Long resolveAisleCategoryId(String aisleCode, Long fallbackId) {
        if (aisleCode != null && !aisleCode.isBlank()) {
            Long mapped = AISLE_CODE_TO_ID.get(aisleCode.trim().toUpperCase(Locale.ROOT));
            if (mapped != null) {
                return mapped;
            }
        }
        if (fallbackId != null) {
            return fallbackId;
        }
        return 6L;
    }
}
