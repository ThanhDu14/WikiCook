package com.wikicook.recipe.service;

import com.wikicook.recipe.dto.IssueDto;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;

/**
 * A 060 business error with its HTTP status, contract {@code code} and extra ProblemDetail properties
 * ({@code issues}, {@code current}, {@code retryAt}). Turned into a ProblemDetail by {@code RecipeExceptionHandler}.
 */
public class RecipeException extends RuntimeException {

    private final HttpStatus status;
    private final String code;
    private final Map<String, Object> properties;

    private RecipeException(HttpStatus status, String code, String detail, Map<String, Object> properties) {
        super(detail);
        this.status = status;
        this.code = code;
        this.properties = properties;
    }

    private static RecipeException of(HttpStatus status, String code, String detail) {
        return new RecipeException(status, code, detail, Map.of());
    }

    private static RecipeException of(HttpStatus status, String code, String detail, String key, Object value) {
        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put(key, value);
        return new RecipeException(status, code, detail, properties);
    }

    /** Missing, or not visible to the caller: the same answer for both (NFR-004). */
    public static RecipeException notFound() {
        return of(HttpStatus.NOT_FOUND, "NOT_FOUND", "Recipe not found");
    }

    public static RecipeException validation(List<IssueDto> issues) {
        return of(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "The document is not valid", "issues", issues);
    }

    /** {@code current} is the server copy (a {@code RecipeDraftDto}), so the client can show both (RE-10). */
    public static RecipeException versionConflict(Object current) {
        return of(HttpStatus.CONFLICT, "VERSION_CONFLICT", "The recipe was changed on another device", "current",
                current);
    }

    public static RecipeException notEditable() {
        return of(HttpStatus.CONFLICT, "NOT_EDITABLE", "The recipe cannot be edited in its current status");
    }

    public static RecipeException invalidTransition() {
        return of(HttpStatus.CONFLICT, "INVALID_TRANSITION", "This status change is not allowed");
    }

    public static RecipeException incomplete(List<IssueDto> issues) {
        return of(HttpStatus.UNPROCESSABLE_ENTITY, "INCOMPLETE", "Required items are missing", "issues", issues);
    }

    public static RecipeException draftLimit() {
        return of(HttpStatus.CONFLICT, "DRAFT_LIMIT", "Too many open drafts");
    }

    public static RecipeException submitLimit(Instant retryAt) {
        return of(HttpStatus.TOO_MANY_REQUESTS, "SUBMIT_LIMIT", "Too many submissions in 24 hours", "retryAt",
                retryAt.toString());
    }

    public static RecipeException fileTooLarge() {
        return of(HttpStatus.PAYLOAD_TOO_LARGE, "FILE_TOO_LARGE", "The image is larger than 5 MB");
    }

    public static RecipeException unsupportedMediaType() {
        return of(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "UNSUPPORTED_MEDIA_TYPE", "Only JPEG, PNG and WebP images");
    }

    public HttpStatus status() {
        return status;
    }

    public String code() {
        return code;
    }

    public Map<String, Object> properties() {
        return properties;
    }
}
