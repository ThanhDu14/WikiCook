package com.wikicook.recipe.controller;

import com.wikicook.recipe.service.MediaService;
import com.wikicook.recipe.service.MediaService.MediaFile;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * {@code GET /api/v1/media/{storageKey}}: uploaded image bytes. Keys are random and never reused, so responses are
 * cached for a year. Week 7 does not check the owner on reads (plan "Known Gaps").
 */
@RestController
@Tag(name = "Recipe editor (060)")
public class MediaController {

    /** Contract text of the header. */
    static final String CACHE = "public, max-age=31536000, immutable";

    private final MediaService media;

    public MediaController(MediaService media) {
        this.media = media;
    }

    @GetMapping("/api/v1/media/{storageKey}")
    @Operation(operationId = "getMedia", summary = "Uploaded image bytes")
    public ResponseEntity<Resource> get(@PathVariable String storageKey) {
        MediaFile file = media.load(storageKey);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.contentType()))
                .header(HttpHeaders.CACHE_CONTROL, CACHE)
                .header("X-Content-Type-Options", "nosniff")
                .body(file.resource());
    }
}
