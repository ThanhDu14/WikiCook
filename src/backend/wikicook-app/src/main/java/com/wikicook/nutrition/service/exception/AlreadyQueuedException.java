package com.wikicook.nutrition.service.exception;

import org.springframework.http.HttpStatus;

/** {@code ALREADY_QUEUED}: The same recipe and ingredient list is already waiting or being estimated (research R6). */
public class AlreadyQueuedException extends NutritionException {

    public AlreadyQueuedException() {
        super(HttpStatus.CONFLICT, "ALREADY_QUEUED", "An estimate for these ingredients is already queued");
    }
}
