package com.wikicook.collection.controller;

import com.wikicook.collection.exception.CollectionException;
import com.wikicook.collection.exception.ProblemCode;
import jakarta.validation.ConstraintViolationException;
import java.net.URI;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * RFC 7807 with a {@code code} for the errors of {@code com.wikicook.collection} only (same shape as 100's advice).
 * It does not catch security exceptions or {@code Exception}: 401/403 stay with 010 and a 500 goes to the global handler.
 */
@RestControllerAdvice(basePackages = "com.wikicook.collection")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CollectionExceptionHandler {

    @ExceptionHandler(CollectionException.class)
    ProblemDetail handleDomain(CollectionException ex) {
        return problem(ex.code());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class,
            ConstraintViolationException.class})
    ProblemDetail handleInvalid(Exception ex) {
        return problem(ProblemCode.VALIDATION_ERROR);
    }

    private static ProblemDetail problem(ProblemCode code) {
        HttpStatus status = code.status();
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, code.message());
        problem.setType(URI.create("https://wikicook.com/errors/" + code.name().toLowerCase().replace('_', '-')));
        problem.setTitle(status.getReasonPhrase());
        problem.setProperty("code", code.name());
        return problem;
    }
}
