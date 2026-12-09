package com.wikicook.collection.controller;

import com.wikicook.collection.dto.CollectionList;
import com.wikicook.collection.dto.CollectionNameRequest;
import com.wikicook.collection.dto.CollectionRecipePage;
import com.wikicook.collection.dto.CollectionSummary;
import com.wikicook.collection.dto.RemovedCount;
import com.wikicook.collection.service.CollectionQueryService;
import com.wikicook.collection.service.CollectionService;
import com.wikicook.collection.service.SavedRecipeService;
import com.wikicook.common.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Collections of the caller (contracts/openapi.yaml). The user is always {@link CurrentUser#id()}, never a parameter. */
@RestController
@RequestMapping("/api/v1/collections")
public class CollectionController {

    private final CollectionService collections;
    private final CollectionQueryService queries;
    private final SavedRecipeService saved;
    private final CurrentUser currentUser;

    public CollectionController(CollectionService collections, CollectionQueryService queries, SavedRecipeService saved,
                                CurrentUser currentUser) {
        this.collections = collections;
        this.queries = queries;
        this.saved = saved;
        this.currentUser = currentUser;
    }

    @GetMapping
    public CollectionList list(@RequestParam(required = false) Long recipeId) {
        return queries.list(currentUser.id(), recipeId);
    }

    @PostMapping
    public ResponseEntity<CollectionSummary> create(@Valid @RequestBody CollectionNameRequest request) {
        long userId = currentUser.id();
        long id = collections.create(userId, request.name()).id();
        return ResponseEntity.status(HttpStatus.CREATED).body(summaryOf(userId, id));
    }

    @PatchMapping("/{collectionId}")
    public CollectionSummary rename(@PathVariable long collectionId, @Valid @RequestBody CollectionNameRequest request) {
        long userId = currentUser.id();
        collections.rename(userId, collectionId, request.name());
        return summaryOf(userId, collectionId);
    }

    @DeleteMapping("/{collectionId}")
    public ResponseEntity<Void> delete(@PathVariable long collectionId) {
        collections.delete(currentUser.id(), collectionId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{collectionId}/recipes")
    public CollectionRecipePage recipes(@PathVariable long collectionId,
                                        @RequestParam(defaultValue = "ADDED") String sort,
                                        @RequestParam(defaultValue = "1") int page,
                                        @RequestParam(defaultValue = "20") int size) {
        return queries.page(currentUser.id(), collectionId, sort, page, size);
    }

    @PutMapping("/{collectionId}/recipes/{recipeId}")
    public ResponseEntity<Void> add(@PathVariable long collectionId, @PathVariable long recipeId) {
        saved.addToCollection(currentUser.id(), collectionId, recipeId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{collectionId}/recipes/{recipeId}")
    public ResponseEntity<Void> remove(@PathVariable long collectionId, @PathVariable long recipeId) {
        saved.removeFromCollection(currentUser.id(), collectionId, recipeId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{collectionId}/recipes/unavailable")
    public RemovedCount removeUnavailable(@PathVariable long collectionId) {
        return saved.removeUnavailable(currentUser.id(), collectionId);
    }

    private CollectionSummary summaryOf(long userId, long collectionId) {
        return queries.page(userId, collectionId, "ADDED", 1, 1).collection();
    }
}
