package com.wikicook.admin.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.wikicook.admin.exception.AdminDomainException;
import com.wikicook.admin.exception.AdminErrorCode;
import jakarta.validation.ConstraintViolationException;
import java.net.URI;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

class AdminExceptionHandlerTest {

    private final AdminExceptionHandler handler = new AdminExceptionHandler();

    static Stream<Arguments> errorCodes() {
        return Stream.of(
                Arguments.of(AdminErrorCode.VALIDATION_ERROR, HttpStatus.BAD_REQUEST,
                        "https://wikicook.com/errors/validation-error"),
                Arguments.of(AdminErrorCode.SELF_MODERATION_FORBIDDEN, HttpStatus.FORBIDDEN,
                        "https://wikicook.com/errors/self-moderation-forbidden"),
                Arguments.of(AdminErrorCode.STAFF_REPORT_RESTRICTED, HttpStatus.FORBIDDEN,
                        "https://wikicook.com/errors/staff-report-restricted"),
                Arguments.of(AdminErrorCode.RESOURCE_NOT_FOUND, HttpStatus.NOT_FOUND,
                        "https://wikicook.com/errors/resource-not-found"),
                Arguments.of(AdminErrorCode.MODERATION_CONFLICT, HttpStatus.CONFLICT,
                        "https://wikicook.com/errors/concurrent-moderation-conflict"),
                Arguments.of(AdminErrorCode.DUPLICATE_TAXONOMY_NAME, HttpStatus.CONFLICT,
                        "https://wikicook.com/errors/duplicate-taxonomy-name"),
                Arguments.of(AdminErrorCode.INVALID_RECIPE_TRANSITION, HttpStatus.UNPROCESSABLE_ENTITY,
                        "https://wikicook.com/errors/invalid-recipe-transition"),
                Arguments.of(AdminErrorCode.TAXONOMY_IN_USE, HttpStatus.UNPROCESSABLE_ENTITY,
                        "https://wikicook.com/errors/taxonomy-in-use"),
                Arguments.of(AdminErrorCode.FEATURED_LIMIT_EXCEEDED, HttpStatus.UNPROCESSABLE_ENTITY,
                        "https://wikicook.com/errors/featured-limit-exceeded"));
    }

    @ParameterizedTest(name = "{0} maps to {1}")
    @MethodSource("errorCodes")
    @DisplayName("Every AdminErrorCode maps to RFC 7807 ProblemDetail with code and type URI")
    void everyCodeMapsToRfc7807ProblemDetail(AdminErrorCode code, HttpStatus status, String typeUri) {
        AdminDomainException ex = new AdminDomainException(code, "Chi tiết lỗi kiểm thử");

        ResponseEntity<ProblemDetail> response = handler.handleDomain(ex);

        assertThat(response.getStatusCode()).isEqualTo(status);
        ProblemDetail body = response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.getStatus()).isEqualTo(status.value());
        assertThat(body.getType()).isEqualTo(URI.create(typeUri));
        assertThat(body.getDetail()).isEqualTo("Chi tiết lỗi kiểm thử");
        assertThat(body.getProperties()).containsEntry("code", code.name());
    }

    @Test
    @DisplayName("Invalid input and constraint violations map to 400 VALIDATION_ERROR")
    void invalidInputMapsToValidationError() {
        HttpMessageNotReadableException unreadable = new HttpMessageNotReadableException(
                "Malformed JSON", new MockHttpInputMessage(new byte[0]));
        ProblemDetail problem = handler.handleInvalidInput(unreadable);
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(problem.getProperties()).containsEntry("code", "VALIDATION_ERROR");

        ProblemDetail constraintProblem = handler.handleConstraintViolation(
                new ConstraintViolationException("Invalid param", Set.of()));
        assertThat(constraintProblem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(constraintProblem.getProperties()).containsEntry("code", "VALIDATION_ERROR");
    }

    @Test
    @DisplayName("Advice is scoped to com.wikicook.admin and never catches AccessDeniedException or generic Exception")
    void adviceIsScopedAndDoesNotSwallowSecurityOrGenericExceptions() {
        RestControllerAdvice advice = AdminExceptionHandler.class.getAnnotation(RestControllerAdvice.class);
        assertThat(advice).isNotNull();
        assertThat(advice.basePackages()).containsExactly("com.wikicook.admin");

        assertThat(AdminErrorCode.values()).hasSize(9);

        for (var method : AdminExceptionHandler.class.getDeclaredMethods()) {
            ExceptionHandler eh = method.getAnnotation(ExceptionHandler.class);
            if (eh != null) {
                assertThat(eh.value())
                        .doesNotContain(AccessDeniedException.class, Exception.class, RuntimeException.class, Throwable.class);
            }
        }
        assertThat(mock(AccessDeniedException.class)).isNotNull();
    }
}
