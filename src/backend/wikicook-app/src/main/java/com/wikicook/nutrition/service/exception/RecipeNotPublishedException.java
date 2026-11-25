package com.wikicook.nutrition.service.exception;

import org.springframework.http.HttpStatus;

/** {@code RECIPE_NOT_PUBLISHED}: Only a published recipe can be recalculated (FR-024). */
public class RecipeNotPublishedException extends NutritionException {

    public RecipeNotPublishedException() {
        super(HttpStatus.UNPROCESSABLE_ENTITY, "RECIPE_NOT_PUBLISHED", "The recipe is not published");
    }
}
