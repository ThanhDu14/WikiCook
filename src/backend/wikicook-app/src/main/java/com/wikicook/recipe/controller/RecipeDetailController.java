package com.wikicook.recipe.controller;

import com.wikicook.recipe.dto.RecipeDetailDto;
import com.wikicook.recipe.service.RecipeDetailService;
import com.wikicook.search.port.SearchViewerPort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * {@code GET /api/v1/recipes/{id}}. The viewer comes from 020's {@link SearchViewerPort}, which allows guests (no
 * header = guest), unlike the editor endpoints. Digits only, so it never shadows {@code /recipes/search}.
 */
@RestController
@Tag(name = "Recipe detail (060)")
public class RecipeDetailController {

    private final RecipeDetailService service;
    private final SearchViewerPort viewer;

    public RecipeDetailController(RecipeDetailService service, SearchViewerPort viewer) {
        this.service = service;
        this.viewer = viewer;
    }

    @GetMapping("/api/v1/recipes/{id:\\d+}")
    @Operation(operationId = "getRecipeDetail", summary = "Recipe detail page content owned by 060")
    public RecipeDetailDto detail(@PathVariable long id) {
        return service.detail(id, viewer.currentUserId());
    }
}
