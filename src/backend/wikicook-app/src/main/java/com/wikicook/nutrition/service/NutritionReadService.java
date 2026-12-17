package com.wikicook.nutrition.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.nutrition.domain.DietLabel;
import com.wikicook.nutrition.domain.RecipeNutrition;
import com.wikicook.nutrition.dto.NutritionState;
import com.wikicook.nutrition.dto.RecipeNutritionDto;
import com.wikicook.nutrition.dto.RecipeNutritionDto.Excluded;
import com.wikicook.nutrition.repository.PublishedRecipeQuery;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.nutrition.service.exception.RecipeNotFoundException;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * The public read of an estimate (FR-007, FR-014): only what is stored, mapped as in data-model.md section 4. A failed
 * or hidden estimate is {@code NO_DATA} and the reason never leaves this class (US1-4, US7-4).
 */
@Service
public class NutritionReadService {

    private final PublishedRecipeQuery recipes;
    private final RecipeNutritionRepository rows;
    private final EstimationInputBuilder catalogue;
    private final ObjectMapper json;

    public NutritionReadService(PublishedRecipeQuery recipes, RecipeNutritionRepository rows,
            EstimationInputBuilder catalogue, ObjectMapper json) {
        this.recipes = recipes;
        this.rows = rows;
        this.catalogue = catalogue;
        this.json = json;
    }

    /** @throws RecipeNotFoundException when the recipe does not exist or is not published */
    public RecipeNutritionDto getForRecipe(long recipeId) {
        Integer servings = recipes.servingsOfPublished(recipeId).orElseThrow(RecipeNotFoundException::new);
        Optional<RecipeNutrition> found = rows.findById(recipeId);
        if (found.isEmpty() || found.get().hidden()) {
            return RecipeNutritionDto.empty(recipeId, NutritionState.NO_DATA, servings);
        }
        RecipeNutrition row = found.get();
        return switch (row.status()) {
            case CALCULATING -> RecipeNutritionDto.empty(recipeId, NutritionState.CALCULATING, servings);
            case FAILED -> RecipeNutritionDto.empty(recipeId, NutritionState.NO_DATA, servings);
            case AVAILABLE -> new RecipeNutritionDto(recipeId, NutritionState.AVAILABLE, row.lowConfidence(),
                    servings, row.kcal(), row.proteinG(), row.carbsG(), row.fatG(), currentLabels(row),
                    excluded(row.excludedIngredients()), row.computedAt());
        };
    }

    /**
     * FR-011 again at read time: the catalogue can gain an allergen link or a kind after the estimate was stored, and
     * a label it now contradicts must not be shown (SC-004).
     */
    private List<DietLabel> currentLabels(RecipeNutrition row) {
        if (row.dietLabels().isEmpty()) {
            return row.dietLabels();
        }
        CatalogueFacts facts = catalogue.catalogueFacts(row.recipeId());
        return row.dietLabels().stream().filter(label -> !NutritionValidator.contradicts(label, facts)).toList();
    }

    private Excluded excluded(String text) {
        if (text == null) {
            return Excluded.NONE;
        }
        try {
            Excluded parsed = json.readValue(text, Excluded.class);
            return parsed == null ? Excluded.NONE : parsed;
        } catch (JsonProcessingException e) {
            return Excluded.NONE; // written by EstimationService; a broken value only loses the names
        }
    }
}
