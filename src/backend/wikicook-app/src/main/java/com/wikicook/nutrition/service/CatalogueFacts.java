package com.wikicook.nutrition.service;

import com.wikicook.nutrition.domain.IngredientKind;
import java.util.Set;

/**
 * What the ingredient catalogue says about a recipe, from <b>every</b> ingredient, optional and "to taste" ones too
 * (research R8). The validator drops an AI diet label that contradicts it (FR-011).
 *
 * @param allergenCodes {@code allergens.code} reached through {@code ingredient_allergens}
 * @param unmeasured    an ingredient that is not optional has no amount ("vừa ăn"): how salty the dish is, is unknown
 */
public record CatalogueFacts(Set<String> allergenCodes, Set<IngredientKind> kinds, boolean unmeasured) {

    public CatalogueFacts(Set<String> allergenCodes, Set<IngredientKind> kinds) {
        this(allergenCodes, kinds, false);
    }

    public CatalogueFacts {
        allergenCodes = Set.copyOf(allergenCodes);
        kinds = Set.copyOf(kinds);
    }
}
