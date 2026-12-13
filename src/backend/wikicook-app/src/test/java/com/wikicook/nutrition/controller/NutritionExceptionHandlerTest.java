package com.wikicook.nutrition.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.wikicook.nutrition.service.exception.AlreadyQueuedException;
import com.wikicook.nutrition.service.exception.NoEstimateException;
import com.wikicook.nutrition.service.exception.RecipeNotFoundException;
import com.wikicook.nutrition.service.exception.RecipeNotPublishedException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** T011: every nutrition error is a ProblemDetail with a stable {@code code} and no internals (constitution IV). */
@WebMvcTest(controllers = NutritionExceptionHandlerTest.FakeController.class)
@AutoConfigureMockMvc(addFilters = false) // the handler is under test, not the security of 010
@Import(NutritionExceptionHandlerTest.FakeController.class)
class NutritionExceptionHandlerTest {

    @Autowired
    MockMvc mvc;

    record Hide(@NotBlank @Size(max = 300) String reason) {
    }

    @RestController
    @Validated
    static class FakeController {

        @GetMapping("/test/nu/{error}")
        void fail(@PathVariable String error) {
            throw switch (error) {
                case "missing" -> new RecipeNotFoundException();
                case "unpublished" -> new RecipeNotPublishedException();
                case "none" -> new NoEstimateException();
                case "queued" -> new AlreadyQueuedException();
                default -> new IllegalStateException("provider said: quota exceeded for key AIza-secret");
            };
        }

        @GetMapping("/test/nu/recipes/{recipeId}")
        void recipe(@PathVariable @Min(1) long recipeId) {
        }

        @PostMapping("/test/nu/hide")
        void hide(@Valid @RequestBody Hide body) {
        }
    }

    @Test
    void recipeNotFoundIs404() throws Exception {
        mvc.perform(get("/test/nu/missing"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("RECIPE_NOT_FOUND"));
    }

    @Test
    void recipeNotPublishedIs422() throws Exception {
        mvc.perform(get("/test/nu/unpublished"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("RECIPE_NOT_PUBLISHED"));
    }

    @Test
    void noEstimateIs404() throws Exception {
        mvc.perform(get("/test/nu/none"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NO_ESTIMATE"));
    }

    @Test
    void alreadyQueuedIs409() throws Exception {
        mvc.perform(get("/test/nu/queued"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ALREADY_QUEUED"));
    }

    @Test
    void invalidInputIsValidationError() throws Exception {
        mvc.perform(get("/test/nu/recipes/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mvc.perform(get("/test/nu/recipes/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mvc.perform(post("/test/nu/hide").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"" + "x".repeat(301) + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mvc.perform(post("/test/nu/hide").contentType(MediaType.APPLICATION_JSON).content("{oops"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void unexpectedErrorsLeakNothing() throws Exception {
        mvc.perform(get("/test/nu/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(not(containsString("provider"))))
                .andExpect(content().string(not(containsString("AIza"))))
                .andExpect(content().string(not(containsString("Exception"))))
                .andExpect(content().string(not(containsString("at com.wikicook"))));
    }
}
