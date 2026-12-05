package com.wikicook.recipe.controller;

import com.wikicook.recipe.service.CoverImageService;
import com.wikicook.recipe.service.RecipeException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.IOException;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** {@code POST /api/v1/recipes/{id}/cover} (multipart field {@code file}). */
@RestController
@Tag(name = "Recipe editor (060)")
public class RecipeCoverController {

    private final CoverImageService covers;
    private final RecipeAuthor author;

    public RecipeCoverController(CoverImageService covers, RecipeAuthor author) {
        this.covers = covers;
        this.author = author;
    }

    @PostMapping(path = "/api/v1/recipes/{id:\\d+}/cover", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(operationId = "uploadCover", summary = "Upload or replace the cover photo (JPEG / PNG / WebP, ≤ 5 MB)")
    public Map<String, String> upload(@PathVariable long id, @RequestPart("file") MultipartFile file)
            throws IOException {
        long authorId = author.id();
        if (file.getSize() > CoverImageService.MAX_BYTES) {
            throw RecipeException.fileTooLarge();
        }
        return Map.of("coverImageUrl", covers.upload(id, authorId, file.getBytes()));
    }
}
