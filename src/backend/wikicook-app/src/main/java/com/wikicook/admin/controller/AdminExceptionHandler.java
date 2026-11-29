package com.wikicook.admin.controller;

import com.wikicook.admin.exception.AdminDomainException;
import com.wikicook.admin.exception.AdminErrorCode;
import jakarta.validation.ConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Scoped RFC 7807 {@link ProblemDetail} translator for {@code com.wikicook.admin} controllers.
 *
 * <p>Deliberately never catches {@code AccessDeniedException}, {@code AuthException}, or generic {@code Exception}
 * so method-security {@code 403}s and {@code 010} sanction exceptions are handled by {@code SecurityExceptionAdvice}
 * and unexpected {@code 500}s fall through to {@code GlobalExceptionHandler} with zero stack-trace leakage.
 */
@RestControllerAdvice(basePackages = "com.wikicook.admin")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AdminExceptionHandler {

    @ExceptionHandler(AdminDomainException.class)
    public ResponseEntity<ProblemDetail> handleDomain(AdminDomainException exception) {
        return ResponseEntity.status(exception.code().status()).body(exception.toProblemDetail());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleInvalidBody(MethodArgumentNotValidException exception) {
        List<FieldErrorItem> errors = new ArrayList<>();
        exception.getBindingResult().getAllErrors().forEach(error -> {
            if (error instanceof FieldError field) {
                errors.add(new FieldErrorItem(field.getField(), mapValidationCode(field.getCode())));
            } else {
                errors.add(new FieldErrorItem(error.getObjectName(), mapValidationCode(error.getCode())));
            }
        });
        return buildValidationProblem("Dữ liệu đầu vào không hợp lệ.", errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException exception) {
        List<FieldErrorItem> errors = exception.getConstraintViolations().stream()
                .map(v -> new FieldErrorItem(v.getPropertyPath().toString(), "INVALID_VALUE"))
                .toList();
        return buildValidationProblem("Tham số truy vấn không hợp lệ.", errors);
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class,
            HandlerMethodValidationException.class
    })
    public ProblemDetail handleInvalidInput(Exception exception) {
        return buildValidationProblem("Yêu cầu không đúng định dạng hợp lệ.", List.of());
    }

    private static ProblemDetail buildValidationProblem(String detail, List<FieldErrorItem> errors) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(AdminErrorCode.VALIDATION_ERROR.status(), detail);
        problem.setTitle(AdminErrorCode.VALIDATION_ERROR.status().getReasonPhrase());
        problem.setType(AdminErrorCode.VALIDATION_ERROR.typeUri());
        problem.setProperty("code", AdminErrorCode.VALIDATION_ERROR.name());
        if (!errors.isEmpty()) {
            problem.setProperty("errors", errors);
        }
        return problem;
    }

    private static String mapValidationCode(String constraint) {
        if (constraint == null) {
            return "INVALID_FORMAT";
        }
        return switch (constraint) {
            case "NotBlank", "NotNull", "NotEmpty" -> "REQUIRED";
            case "Size", "Max", "Length" -> "TOO_LONG";
            case "Min" -> "TOO_SMALL";
            default -> "INVALID_FORMAT";
        };
    }

    public record FieldErrorItem(String field, String code) {
    }
}
