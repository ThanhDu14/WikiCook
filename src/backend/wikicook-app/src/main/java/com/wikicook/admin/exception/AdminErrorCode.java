package com.wikicook.admin.exception;

import java.net.URI;
import org.springframework.http.HttpStatus;

/**
 * Standardized RFC 7807 error codes and type URIs for {@code com.wikicook.admin}
 * ({@code data-model.md} §4.7, {@code contracts/openapi.yaml}).
 */
public enum AdminErrorCode {
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "https://wikicook.com/errors/validation-error"),
    SELF_MODERATION_FORBIDDEN(HttpStatus.FORBIDDEN, "https://wikicook.com/errors/self-moderation-forbidden"),
    STAFF_REPORT_RESTRICTED(HttpStatus.FORBIDDEN, "https://wikicook.com/errors/staff-report-restricted"),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "https://wikicook.com/errors/resource-not-found"),
    MODERATION_CONFLICT(HttpStatus.CONFLICT, "https://wikicook.com/errors/concurrent-moderation-conflict"),
    DUPLICATE_TAXONOMY_NAME(HttpStatus.CONFLICT, "https://wikicook.com/errors/duplicate-taxonomy-name"),
    INVALID_RECIPE_TRANSITION(HttpStatus.UNPROCESSABLE_ENTITY, "https://wikicook.com/errors/invalid-recipe-transition"),
    TAXONOMY_IN_USE(HttpStatus.UNPROCESSABLE_ENTITY, "https://wikicook.com/errors/taxonomy-in-use"),
    FEATURED_LIMIT_EXCEEDED(HttpStatus.UNPROCESSABLE_ENTITY, "https://wikicook.com/errors/featured-limit-exceeded");

    private final HttpStatus status;
    private final URI typeUri;

    AdminErrorCode(HttpStatus status, String typeUri) {
        this.status = status;
        this.typeUri = URI.create(typeUri);
    }

    public HttpStatus status() {
        return status;
    }

    public URI typeUri() {
        return typeUri;
    }
}
