package com.wikicook.review.controller;

import com.wikicook.review.exception.CooksnapProcessingException;
import com.wikicook.review.exception.RateLimitExceededException;
import com.wikicook.review.exception.ReportAlreadyExistsException;
import com.wikicook.review.exception.ReviewAlreadyExistsException;
import com.wikicook.review.exception.ReviewNotFoundException;
import com.wikicook.review.exception.ReviewUnderModerationException;
import com.wikicook.review.exception.ReviewValidationException;
import com.wikicook.review.exception.ReviewValidationException.InvalidParam;
import com.wikicook.review.exception.SelfHelpfulVoteForbiddenException;
import com.wikicook.review.exception.SelfReportForbiddenException;
import com.wikicook.review.exception.SelfReviewForbiddenException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice(basePackageClasses = ReviewController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ReviewExceptionHandler {

    private static final URI VALIDATION_ERROR_TYPE = URI.create("https://wikicook.com/errors/validation-error");
    private static final String VALIDATION_ERROR_DETAIL =
            "Dữ liệu đánh giá không hợp lệ. Vui lòng kiểm tra lại các trường thông tin.";

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        Map<String, String> byField = new LinkedHashMap<>();
        for (ObjectError error : ex.getBindingResult().getAllErrors()) {
            String fieldName = error instanceof FieldError fieldError ? fieldError.getField() : error.getObjectName();
            String reason = error.getDefaultMessage() != null && !error.getDefaultMessage().isBlank()
                    ? error.getDefaultMessage()
                    : "Giá trị không hợp lệ.";
            boolean isRequiredConstraint = error instanceof FieldError fieldError
                    && ("NotBlank".equals(fieldError.getCode()) || "NotNull".equals(fieldError.getCode()));
            if (!byField.containsKey(fieldName) || isRequiredConstraint) {
                byField.put(fieldName, reason);
            }
        }
        List<InvalidParam> invalidParams = byField.entrySet().stream()
                .map(entry -> new InvalidParam(entry.getKey(), entry.getValue()))
                .toList();
        return buildValidationProblem(invalidParams);
    }

    @ExceptionHandler(ReviewValidationException.class)
    public ProblemDetail handleReviewValidation(ReviewValidationException ex) {
        return buildValidationProblem(ex.getInvalidParams());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
        List<InvalidParam> invalidParams = ex.getConstraintViolations().stream()
                .map(violation -> {
                    String path = violation.getPropertyPath().toString();
                    int dot = path.lastIndexOf('.');
                    String name = dot >= 0 ? path.substring(dot + 1) : path;
                    String reason = violation.getMessage() != null && !violation.getMessage().isBlank()
                            ? violation.getMessage()
                            : "Giá trị không hợp lệ.";
                    return new InvalidParam(name, reason);
                })
                .toList();
        return buildValidationProblem(invalidParams);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail handleMissingParam(MissingServletRequestParameterException ex) {
        return buildValidationProblem(List.of(
                new InvalidParam(ex.getParameterName(), "Thiếu tham số bắt buộc: " + ex.getParameterName())
        ));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return buildValidationProblem(List.of(
                new InvalidParam(ex.getName(), "Giá trị không đúng định dạng hợp lệ.")
        ));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadableBody(HttpMessageNotReadableException ex) {
        return buildValidationProblem(List.of());
    }

    private ProblemDetail buildValidationProblem(List<InvalidParam> invalidParams) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, VALIDATION_ERROR_DETAIL);
        problem.setTitle("Bad Request");
        problem.setType(VALIDATION_ERROR_TYPE);
        problem.setProperty("invalidParams", invalidParams);
        return problem;
    }

    @ExceptionHandler(SelfReviewForbiddenException.class)
    public ProblemDetail handleSelfReviewForbidden(SelfReviewForbiddenException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
        problem.setTitle("Forbidden");
        problem.setType(URI.create("https://wikicook.com/errors/self-review-forbidden"));
        return problem;
    }

    @ExceptionHandler(SelfHelpfulVoteForbiddenException.class)
    public ProblemDetail handleSelfHelpfulVoteForbidden(SelfHelpfulVoteForbiddenException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
        problem.setTitle("Forbidden");
        problem.setType(URI.create("https://wikicook.com/errors/self-helpful-vote-forbidden"));
        return problem;
    }

    @ExceptionHandler(SelfReportForbiddenException.class)
    public ProblemDetail handleSelfReportForbidden(SelfReportForbiddenException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
        problem.setTitle("Forbidden");
        problem.setType(URI.create("https://wikicook.com/errors/self-report-forbidden"));
        return problem;
    }

    @ExceptionHandler(ReviewAlreadyExistsException.class)
    public ProblemDetail handleReviewAlreadyExists(ReviewAlreadyExistsException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Conflict");
        problem.setType(URI.create("https://wikicook.com/errors/review-already-exists"));
        return problem;
    }

    @ExceptionHandler(ReviewUnderModerationException.class)
    public ProblemDetail handleReviewUnderModeration(ReviewUnderModerationException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Conflict");
        problem.setType(URI.create("https://wikicook.com/errors/review-under-moderation"));
        return problem;
    }

    @ExceptionHandler(ReportAlreadyExistsException.class)
    public ProblemDetail handleReportAlreadyExists(ReportAlreadyExistsException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Conflict");
        problem.setType(URI.create("https://wikicook.com/errors/report-already-exists"));
        return problem;
    }

    @ExceptionHandler(RateLimitExceededException.class)
    public ProblemDetail handleRateLimitExceeded(RateLimitExceededException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.TOO_MANY_REQUESTS, ex.getMessage());
        problem.setTitle("Too Many Requests");
        problem.setType(URI.create("https://wikicook.com/errors/rate-limit-exceeded"));
        return problem;
    }

    @ExceptionHandler(ReviewNotFoundException.class)
    public ProblemDetail handleReviewNotFound(ReviewNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Not Found");
        problem.setType(URI.create("https://wikicook.com/errors/review-not-found"));
        return problem;
    }

    @ExceptionHandler(CooksnapProcessingException.class)
    public ProblemDetail handleCooksnapProcessing(CooksnapProcessingException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Bad Request");
        problem.setType(URI.create("https://wikicook.com/errors/cooksnap-processing-error"));
        return problem;
    }
}

