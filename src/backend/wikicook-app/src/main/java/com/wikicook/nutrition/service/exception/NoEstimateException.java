package com.wikicook.nutrition.service.exception;

import org.springframework.http.HttpStatus;

/** {@code NO_ESTIMATE}: Hide or unhide a recipe that has never been estimated (FR-025). */
public class NoEstimateException extends NutritionException {

    public NoEstimateException() {
        super(HttpStatus.NOT_FOUND, "NO_ESTIMATE", "The recipe has no nutrition estimate yet");
    }
}
