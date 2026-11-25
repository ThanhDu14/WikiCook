package com.wikicook.nutrition.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.nutrition.domain.RecipeNutrition;
import com.wikicook.nutrition.dto.NutritionState;
import com.wikicook.nutrition.dto.RecipeNutritionDto;
import com.wikicook.nutrition.dto.RecipeNutritionDto.Excluded;
import com.wikicook.nutrition.repository.PublishedRecipeQuery;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.nutrition.service.exception.RecipeNotFoundException;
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
    private final ObjectMapper json;

    public NutritionReadService(PublishedRecipeQuery recipes, RecipeNutritionRepository rows, ObjectMapper json) {
        this.recipes = recipes;
        this.rows = rows;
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
                    servings, row.kcal(), row.proteinG(), row.carbsG(), row.fatG(), row.dietLabels(),
                    excluded(row.excludedIngredients()), row.computedAt());
        };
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
