package com.wikicook.nutrition.service.exception;

import org.springframework.http.HttpStatus;

/** A nutrition error with its HTTP status and the {@code code} of contracts/openapi.yaml. */
public abstract class NutritionException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    protected NutritionException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public HttpStatus status() {
        return status;
    }

    public String code() {
        return code;
    }
}
