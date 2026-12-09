package com.wikicook.collection.controller;

import com.wikicook.collection.dto.SavedStatus;
import com.wikicook.collection.dto.SetCollectionsRequest;
import com.wikicook.collection.dto.UnsaveSnapshot;
import com.wikicook.collection.service.SavedRecipeService;
import com.wikicook.common.security.CurrentUser;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** One-tap save, unsave, Undo and the dialog (US1, US2). The user is always {@link CurrentUser#id()}. */
@RestController
@RequestMapping("/api/v1/saved-recipes")
public class SavedRecipeController {

    private final SavedRecipeService saved;
    private final CurrentUser currentUser;

    public SavedRecipeController(SavedRecipeService saved, CurrentUser currentUser) {
        this.saved = saved;
        this.currentUser = currentUser;
    }

    @GetMapping("/status")
    public List<SavedStatus> status(@RequestParam List<Long> recipeIds) {
        return saved.statuses(currentUser.id(), recipeIds);
    }

    @PutMapping("/{recipeId}")
    public SavedStatus save(@PathVariable long recipeId) {
        return saved.save(currentUser.id(), recipeId);
    }

    @DeleteMapping("/{recipeId}")
    public UnsaveSnapshot unsave(@PathVariable long recipeId) {
        return saved.unsave(currentUser.id(), recipeId);
    }

    @PutMapping("/{recipeId}/collections")
    public SavedStatus setCollections(@PathVariable long recipeId, @Valid @RequestBody SetCollectionsRequest request) {
        return saved.setCollections(currentUser.id(), recipeId, request.collectionIds());
    }

    @PostMapping("/{recipeId}/restore")
    public SavedStatus restore(@PathVariable long recipeId, @Valid @RequestBody UnsaveSnapshot snapshot) {
        // the path wins over the body: a snapshot can only restore the recipe it names in the URL
        return saved.restore(currentUser.id(),
                new UnsaveSnapshot(recipeId, snapshot.savedAt(), snapshot.memberships()));
    }
}
