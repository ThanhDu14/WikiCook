package com.wikicook.recipe.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.wikicook.recipe.dto.IssueDto;
import com.wikicook.recipe.service.RecipeException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/** Every 060 error is a ProblemDetail with a stable {@code code} and never a stack trace (T013). */
@WebMvcTest(controllers = RecipeExceptionHandlerTest.FakeController.class)
@AutoConfigureMockMvc(addFilters = false) // the handler is under test, not the security of 010
@Import(RecipeExceptionHandlerTest.FakeController.class)
class RecipeExceptionHandlerTest {

    @Autowired
    MockMvc mvc;

    @RestController
    static class FakeController {

        record Body(@NotNull Integer version) {
        }

        @GetMapping("/fake/{kind}")
        Object fail(@PathVariable String kind) {
            List<IssueDto> issues = List.of(new IssueDto(1, "general.title", "REQUIRED"));
            throw switch (kind) {
                case "not-found" -> RecipeException.notFound();
                case "validation" -> RecipeException.validation(issues);
                case "conflict" -> RecipeException.versionConflict(Map.of("id", 7, "version", 4));
                case "not-editable" -> RecipeException.notEditable();
                case "transition" -> RecipeException.invalidTransition();
                case "incomplete" -> RecipeException.incomplete(issues);
                case "draft-limit" -> RecipeException.draftLimit();
                case "submit-limit" -> RecipeException.submitLimit(Instant.parse("2026-11-10T03:00:00Z"));
                case "too-large" -> RecipeException.fileTooLarge();
                case "media-type" -> RecipeException.unsupportedMediaType();
                case "upload-limit" -> new MaxUploadSizeExceededException(5_242_880);
                default -> new IllegalStateException("secret internal detail");
            };
        }

        @PostMapping("/fake/body")
        Object body(@Valid @RequestBody Body body) {
            return body;
        }

        @GetMapping("/fake/param")
        Object param(@RequestParam long id) {
            return id;
        }
    }

    @Test
    void notFound() throws Exception {
        mvc.perform(get("/fake/not-found")).andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void validationErrorCarriesIssues() throws Exception {
        mvc.perform(get("/fake/validation")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.issues[0].step").value(1))
                .andExpect(jsonPath("$.issues[0].field").value("general.title"))
                .andExpect(jsonPath("$.issues[0].code").value("REQUIRED"));
    }

    @Test
    void versionConflictCarriesCurrent() throws Exception {
        mvc.perform(get("/fake/conflict")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("VERSION_CONFLICT"))
                .andExpect(jsonPath("$.current.id").value(7))
                .andExpect(jsonPath("$.current.version").value(4));
    }

    @Test
    void conflictCodes() throws Exception {
        mvc.perform(get("/fake/not-editable")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("NOT_EDITABLE"));
        mvc.perform(get("/fake/transition")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_TRANSITION"));
        mvc.perform(get("/fake/draft-limit")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DRAFT_LIMIT"));
    }

    @Test
    void incompleteIs422WithIssues() throws Exception {
        mvc.perform(get("/fake/incomplete")).andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("INCOMPLETE"))
                .andExpect(jsonPath("$.issues[0].code").value("REQUIRED"));
    }

    @Test
    void submitLimitIs429WithRetryAt() throws Exception {
        mvc.perform(get("/fake/submit-limit")).andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("SUBMIT_LIMIT"))
                .andExpect(jsonPath("$.retryAt").value("2026-11-10T03:00:00Z"));
    }

    @Test
    void uploadErrors() throws Exception {
        mvc.perform(get("/fake/too-large")).andExpect(status().isPayloadTooLarge())
                .andExpect(jsonPath("$.code").value("FILE_TOO_LARGE"));
        mvc.perform(get("/fake/upload-limit")).andExpect(status().isPayloadTooLarge())
                .andExpect(jsonPath("$.code").value("FILE_TOO_LARGE"));
        mvc.perform(get("/fake/media-type")).andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.code").value("UNSUPPORTED_MEDIA_TYPE"));
    }

    @Test
    void malformedRequestsAreValidationErrors() throws Exception {
        mvc.perform(post("/fake/body").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mvc.perform(post("/fake/body").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mvc.perform(get("/fake/param").param("id", "abc"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mvc.perform(get("/fake/param"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void unexpectedErrorsHideDetails() throws Exception {
        mvc.perform(get("/fake/boom")).andExpect(status().isInternalServerError())
                .andExpect(content().string(not(containsString("secret"))))
                .andExpect(content().string(not(containsString("IllegalStateException"))));
    }
}
