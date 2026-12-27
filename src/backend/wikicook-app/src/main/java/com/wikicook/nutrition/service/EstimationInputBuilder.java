package com.wikicook.nutrition.service;

import com.wikicook.nutrition.domain.IngredientKind;
import com.wikicook.nutrition.repository.EstimationInputQuery;
import com.wikicook.nutrition.repository.EstimationInputQuery.IngredientRow;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Sorts the ingredients of a recipe into what the AI counts and what it leaves out (FR-012, FR-013), collects the
 * catalogue facts of all of them (research R8) and the fingerprint (research R5).
 */
@Service
public class EstimationInputBuilder {

    private final EstimationInputQuery query;

    public EstimationInputBuilder(EstimationInputQuery query) {
        this.query = query;
    }

    /** @return empty when the recipe does not exist */
    @Transactional(readOnly = true)
    public Optional<EstimationInput> build(long recipeId) {
        return query.servings(recipeId).map(servings -> build(recipeId, servings.value()));
    }

    private EstimationInput build(long recipeId, Integer servings) {
        List<IngredientRow> rows = query.ingredients(recipeId);
        boolean fries = servings != null && FryingOil.fries(query.steps(recipeId));
        List<EstimationInput.IncludedIngredient> included = new ArrayList<>();
        List<String> toTaste = new ArrayList<>();
        List<String> optional = new ArrayList<>();
        Set<IngredientKind> kinds = EnumSet.noneOf(IngredientKind.class);
        List<IngredientLine> lines = new ArrayList<>();
        for (IngredientRow row : rows) {
            kinds.add(row.kind());
            lines.add(new IngredientLine(row.ingredientId(), row.quantity(), row.unitId(), row.optional(),
                    row.position()));
            if (row.optional()) {
                optional.add(row.name());
            } else if (unmeasured(row)) {
                toTaste.add(row.name());
            } else {
                included.add(new EstimationInput.IncludedIngredient(row.name(), fries
                        ? FryingOil.eaten(row.name(), row.quantity(), row.unitName(), servings) : row.quantity(),
                        row.unitName()));
            }
        }
        CatalogueFacts facts = new CatalogueFacts(query.allergenCodes(recipeId), kinds, !toTaste.isEmpty());
        return new EstimationInput(servings, included, toTaste, optional, facts, Fingerprint.of(servings, lines));
    }

    /** What the catalogue says about the recipe today, for checking stored AI labels when they are read (FR-011). */
    @Transactional(readOnly = true)
    public CatalogueFacts catalogueFacts(long recipeId) {
        Set<IngredientKind> kinds = EnumSet.noneOf(IngredientKind.class);
        boolean unmeasured = false;
        for (IngredientRow row : query.ingredients(recipeId)) {
            kinds.add(row.kind());
            unmeasured |= !row.optional() && unmeasured(row);
        }
        return new CatalogueFacts(query.allergenCodes(recipeId), kinds, unmeasured);
    }

    /** "Vừa ăn": no amount the AI could count (FR-012). */
    private static boolean unmeasured(IngredientRow row) {
        return !row.requiresQuantity() || row.quantity() == null;
    }
}
