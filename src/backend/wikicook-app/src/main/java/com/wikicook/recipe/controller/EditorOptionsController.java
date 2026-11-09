package com.wikicook.recipe.controller;

import com.wikicook.recipe.dto.EditorOptionsDto;
import com.wikicook.recipe.service.EditorOptionsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** {@code GET /api/v1/recipes/editor/options} (060 contracts/openapi.yaml). */
@RestController
@Tag(name = "Recipe editor (060)")
public class EditorOptionsController {

    private final EditorOptionsService service;

    public EditorOptionsController(EditorOptionsService service) {
        this.service = service;
    }

    @GetMapping("/api/v1/recipes/editor/options")
    @Operation(operationId = "getEditorOptions", summary = "Lookup lists for the wizard (active rows only)")
    public EditorOptionsDto options() {
        return service.options();
    }
}
