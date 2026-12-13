package com.wikicook.nutrition.service.exception;

import org.springframework.http.HttpStatus;

/** {@code RECIPE_NOT_FOUND}: The recipe does not exist, or is not published (a guest only sees published recipes). */
public class RecipeNotFoundException extends NutritionException {

    public RecipeNotFoundException() {
        super(HttpStatus.NOT_FOUND, "RECIPE_NOT_FOUND", "No published recipe with this id");
    }
}
