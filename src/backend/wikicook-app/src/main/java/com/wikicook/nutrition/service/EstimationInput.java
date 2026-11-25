package com.wikicook.nutrition.service;

import java.math.BigDecimal;
import java.util.List;

/**
 * Everything an estimate is made from. Holds no title, author or user on purpose: nothing personal can reach the
 * prompt (FR-004, NFR-004).
 *
 * @param servings    {@code recipes.servings}; {@code null} means the estimate cannot be made ({@code NO_SERVINGS})
 * @param included    ingredients sent to the AI: a quantity, a measured unit and not optional
 * @param toTaste     names left out because they have no quantity (FR-012); they make the estimate low-confidence
 * @param optional    names left out because they are optional (FR-013)
 * @param facts       allergens and kinds of every ingredient, for the label rules (FR-011)
 * @param fingerprint {@link Fingerprint} of the counted fields
 */
public record EstimationInput(Integer servings, List<IncludedIngredient> included, List<String> toTaste,
                              List<String> optional, CatalogueFacts facts, String fingerprint) {

    public EstimationInput {
        included = List.copyOf(included);
        toTaste = List.copyOf(toTaste);
        optional = List.copyOf(optional);
    }

    /** One prompt line: {@code name | quantity | unit}. */
    public record IncludedIngredient(String name, BigDecimal quantity, String unit) {
    }
}
