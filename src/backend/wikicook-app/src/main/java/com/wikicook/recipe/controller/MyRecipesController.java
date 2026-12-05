package com.wikicook.recipe.controller;

import com.wikicook.recipe.domain.RecipeStatus;
import com.wikicook.recipe.dto.MyRecipesPageDto;
import com.wikicook.recipe.service.MyRecipesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** {@code GET /api/v1/me/recipes} (060 contracts/openapi.yaml). */
@RestController
@Tag(name = "Recipe editor (060)")
public class MyRecipesController {

    private final MyRecipesService service;
    private final RecipeAuthor author;

    public MyRecipesController(MyRecipesService service, RecipeAuthor author) {
        this.service = service;
        this.author = author;
    }

    @GetMapping("/api/v1/me/recipes")
    @Operation(operationId = "listMyRecipes", summary = "The author's recipes, most recently updated first")
    public MyRecipesPageDto list(@RequestParam(required = false) RecipeStatus status,
                                 @RequestParam(defaultValue = "1") int page) {
        return service.list(author.id(), status, page);
    }
}
