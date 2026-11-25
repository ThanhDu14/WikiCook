package com.wikicook.nutrition.service;

import com.wikicook.mealplan.port.DietaryProfilePort;
import com.wikicook.nutrition.dto.RecipeAllergensDto;
import com.wikicook.nutrition.repository.AllergenQuery;
import com.wikicook.nutrition.repository.PublishedRecipeQuery;
import com.wikicook.nutrition.service.exception.RecipeNotFoundException;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Allergen warnings of a recipe (FR-017, FR-018): from the catalogue, independent of the estimate. For a signed-in
 * reader each allergen says whether it is in their dietary profile. If the profile cannot be read the warnings are
 * still returned, only without the mark: a safety warning never disappears because of the profile.
 */
@Service
public class AllergenService {

    private static final Logger log = LoggerFactory.getLogger(AllergenService.class);

    private final PublishedRecipeQuery recipes;
    private final AllergenQuery allergens;
    private final DietaryProfilePort profiles;

    public AllergenService(PublishedRecipeQuery recipes, AllergenQuery allergens, DietaryProfilePort profiles) {
        this.recipes = recipes;
        this.allergens = allergens;
        this.profiles = profiles;
    }

    /** @throws RecipeNotFoundException when the recipe does not exist or is not published */
    public RecipeAllergensDto getForRecipe(long recipeId, Optional<Long> userId) {
        recipes.servingsOfPublished(recipeId).orElseThrow(RecipeNotFoundException::new);
        Optional<Set<Long>> mine = userId.flatMap(this::profileAllergens);
        List<RecipeAllergensDto.Item> items = allergens.forRecipe(recipeId).stream()
                .map(a -> new RecipeAllergensDto.Item(a.code(), a.name(),
                        mine.map(ids -> ids.contains(a.id())).orElse(null)))
                .toList();
        return new RecipeAllergensDto(recipeId, items);
    }

    private Optional<Set<Long>> profileAllergens(long userId) {
        try {
            return Optional.of(profiles.findByUserId(userId).allergenIds());
        } catch (RuntimeException e) {
            log.warn("Allergens shown without the profile mark: {}", e.getClass().getSimpleName());
            return Optional.empty();
        }
    }
}
