package com.wikicook.nutrition.controller;

import com.wikicook.nutrition.service.exception.NutritionException;
import jakarta.validation.ConstraintViolationException;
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

/**
 * ProblemDetail + {@code code} for the nutrition controllers (contracts/openapi.yaml), the same shape as 030 and 031.
 * Anything else goes on to {@code GlobalExceptionHandler}: 500 without details, so no provider message or stack trace
 * reaches a client (constitution IV).
 */
@RestControllerAdvice(basePackages = "com.wikicook.nutrition")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class NutritionExceptionHandler {

    @ExceptionHandler(NutritionException.class)
    ProblemDetail handle(NutritionException ex) {
        return problem(ex.status(), ex.code(), ex.getMessage());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class, HandlerMethodValidationException.class,
            MethodArgumentTypeMismatchException.class, ConstraintViolationException.class})
    ProblemDetail handleInvalidInput(Exception ex) {
        return problem(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "The request is not valid");
    }

    private static ProblemDetail problem(HttpStatus status, String code, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setProperty("code", code);
        return problem;
    }
}
