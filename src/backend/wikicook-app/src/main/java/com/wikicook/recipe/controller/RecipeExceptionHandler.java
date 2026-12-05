package com.wikicook.recipe.controller;

import com.wikicook.recipe.service.RecipeException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

/**
 * ProblemDetail + {@code code} for the 060 controllers (contract {@code Problem}). Runs before
 * {@code GlobalExceptionHandler}, which keeps turning anything unexpected into a 500 without details.
 */
@RestControllerAdvice(basePackages = "com.wikicook.recipe")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RecipeExceptionHandler {

    @ExceptionHandler(RecipeException.class)
    ProblemDetail handle(RecipeException ex) {
        ProblemDetail problem = problem(ex.status(), ex.code(), ex.getMessage());
        ex.properties().forEach(problem::setProperty);
        return problem;
    }

    /** Over {@code spring.servlet.multipart.max-file-size} (multipart is resolved lazily, so it reaches here). */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ProblemDetail handleTooLarge(MaxUploadSizeExceededException ex) {
        return handle(RecipeException.fileTooLarge());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class, MissingServletRequestPartException.class,
            MethodArgumentTypeMismatchException.class, HandlerMethodValidationException.class,
            MultipartException.class})
    ProblemDetail handleInvalidInput(Exception ex) {
        return problem(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "The request is not valid");
    }

    private static ProblemDetail problem(HttpStatus status, String code, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setProperty("code", code);
        return problem;
    }
}
