package com.wikicook.recipe.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** {@code recipe_media}: the cover photo in week 7 (one {@code COVER} row per recipe, research R7). */
@Entity
@Table(name = "recipe_media")
public class RecipeMedia {

    /** Path prefix of {@code GET /api/v1/media/{storageKey}}. */
    public static final String MEDIA_PATH = "/api/v1/media/";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "recipe_id", nullable = false, updatable = false)
    private Long recipeId;

    @Column(name = "step_id")
    private Long stepId;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 10)
    private MediaRole role;

    @Column(name = "position", nullable = false)
    private short position;

    @Column(name = "storage_key", length = 255)
    private String storageKey;

    @Column(name = "external_url", length = 500)
    private String externalUrl;

    @Column(name = "content_type", length = 50)
    private String contentType;

    @Column(name = "size_bytes")
    private Integer sizeBytes;

    @Column(name = "uploaded_by")
    private Long uploadedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected RecipeMedia() {
    }

    public static RecipeMedia cover(long recipeId, Instant now) {
        RecipeMedia media = new RecipeMedia();
        media.recipeId = recipeId;
        media.role = MediaRole.COVER;
        media.createdAt = now;
        media.updatedAt = now;
        return media;
    }

    /** Points the row at an uploaded file (and away from any external URL). */
    public void useUpload(String storageKey, String contentType, int sizeBytes, long uploadedBy, Instant now) {
        this.storageKey = storageKey;
        this.externalUrl = null;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
        this.uploadedBy = uploadedBy;
        this.updatedAt = now;
    }

    public Long getId() {
        return id;
    }

    public Long getRecipeId() {
        return recipeId;
    }

    public MediaRole getRole() {
        return role;
    }

    public String getStorageKey() {
        return storageKey;
    }

    public String getExternalUrl() {
        return externalUrl;
    }

    public String getContentType() {
        return contentType;
    }

    public Integer getSizeBytes() {
        return sizeBytes;
    }

    /** What the client loads: the external URL, or the media endpoint for an uploaded file. */
    public String publicUrl() {
        return externalUrl != null ? externalUrl : MEDIA_PATH + storageKey;
    }
}
