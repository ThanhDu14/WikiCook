package com.wikicook.recipe.controller;

import com.wikicook.recipe.dto.CreateDraftRequest;
import com.wikicook.recipe.dto.RecipeDraftDto;
import com.wikicook.recipe.dto.RecipeDraftInput;
import com.wikicook.recipe.service.RecipeDraftService;
import com.wikicook.recipe.service.RecipeException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Wizard drafts (060 contracts/openapi.yaml): {@code POST /recipes}, {@code GET}/{@code PUT /recipes/{id}/draft}.
 * Ids are digits only, so {@code /recipes/search} and {@code /recipes/featured} of 020 never match here.
 */
@RestController
@Tag(name = "Recipe editor (060)")
public class RecipeDraftController {

    private final RecipeDraftService drafts;
    private final RecipeAuthor author;

    public RecipeDraftController(RecipeDraftService drafts, RecipeAuthor author) {
        this.drafts = drafts;
        this.author = author;
    }

    @PostMapping("/api/v1/recipes")
    @Operation(operationId = "createDraft", summary = "Create an empty draft (idempotent by clientDraftId)")
    public ResponseEntity<RecipeDraftDto> create(@Valid @RequestBody CreateDraftRequest request) {
        RecipeDraftService.Created result = drafts.create(author.id(), request.clientDraftId());
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK).body(result.draft());
    }

    @GetMapping("/api/v1/recipes/{id:\\d+}/draft")
    @Operation(operationId = "getDraft", summary = "Load the author's editable copy, with current submit issues")
    public RecipeDraftDto get(@PathVariable long id) {
        return drafts.load(id, author.id());
    }

    @PutMapping("/api/v1/recipes/{id:\\d+}/draft")
    @Operation(operationId = "saveDraft", summary = "Save the whole wizard document")
    public RecipeDraftDto save(@PathVariable long id, @Valid @RequestBody RecipeDraftInput document) {
        long authorId = author.id();
        try {
            return drafts.save(id, authorId, document);
        } catch (OptimisticLockingFailureException e) {
            // another device saved between our version check and the commit (research R2)
            throw RecipeException.versionConflict(drafts.load(id, authorId));
        }
    }
}
