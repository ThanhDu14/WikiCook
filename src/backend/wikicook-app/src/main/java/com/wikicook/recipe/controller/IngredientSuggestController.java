package com.wikicook.recipe.controller;

import com.wikicook.recipe.dto.IngredientSuggestionDto;
import com.wikicook.recipe.service.IngredientSuggestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** {@code GET /api/v1/ingredients/suggest} (060 contracts/openapi.yaml). */
@RestController
@Tag(name = "Recipe editor (060)")
public class IngredientSuggestController {

    private final IngredientSuggestService service;
    private final RecipeAuthor author;

    public IngredientSuggestController(IngredientSuggestService service, RecipeAuthor author) {
        this.service = service;
        this.author = author;
    }

    @GetMapping("/api/v1/ingredients/suggest")
    @Operation(operationId = "suggestIngredients", summary = "Ingredient suggestions, accent- and case-insensitive")
    public IngredientSuggestionDto.Page suggest(@RequestParam String q) {
        return new IngredientSuggestionDto.Page(service.suggest(q, author.id()));
    }
}
