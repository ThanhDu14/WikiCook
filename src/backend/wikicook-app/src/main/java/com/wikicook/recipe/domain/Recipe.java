package com.wikicook.recipe.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

/**
 * {@code recipes} as far as 060 writes it (data-model 2, integration "Core recipe fields"). {@code search_vector},
 * meal suitability and featured columns are not mapped; rating, source and {@code published_at} are read-only.
 * {@code version} is the optimistic lock of the wizard document (research R2).
 */
@Entity
@Table(name = "recipes")
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "author_id", updatable = false)
    private Long authorId;

    @Column(name = "title", length = 100)
    private String title;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "cuisine_id")
    private Long cuisineId;

    @Column(name = "category_id")
    private Long categoryId;

    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty", length = 10)
    private Difficulty difficulty;

    @Column(name = "prep_time_minutes")
    private Short prepTimeMinutes;

    @Column(name = "cook_time_minutes")
    private Short cookTimeMinutes;

    /** {@code GENERATED ALWAYS … STORED}: read back after every insert and update. */
    @Generated(event = {EventType.INSERT, EventType.UPDATE})
    @Column(name = "total_time_minutes", insertable = false, updatable = false)
    private Short totalTimeMinutes;

    @Column(name = "servings")
    private Short servings;

    @Column(name = "video_url", length = 500)
    private String videoUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "video_platform", length = 10)
    private VideoPlatform videoPlatform;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RecipeStatus status = RecipeStatus.DRAFT;

    @Column(name = "last_wizard_step", nullable = false)
    private short lastWizardStep = 1;

    @Column(name = "rating_avg", insertable = false, updatable = false)
    private BigDecimal ratingAvg;

    @Column(name = "review_count", insertable = false, updatable = false)
    private Integer reviewCount;

    @Column(name = "source_name", insertable = false, updatable = false)
    private String sourceName;

    @Column(name = "source_url", insertable = false, updatable = false)
    private String sourceUrl;

    @Column(name = "client_draft_id", updatable = false)
    private UUID clientDraftId;

    @Version
    @Column(name = "version", nullable = false)
    private int version;

    @Column(name = "submitted_at")
    private Instant submittedAt;

    @Column(name = "published_at", insertable = false, updatable = false)
    private Instant publishedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Recipe() {
    }

    /** A new, empty DRAFT of {@code authorId}. */
    public Recipe(long authorId, UUID clientDraftId, Instant now) {
        this.authorId = authorId;
        this.clientDraftId = clientDraftId;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public void touch(Instant now) {
        this.updatedAt = now;
    }

    /** DRAFT → PENDING (research R10). */
    public void markSubmitted(Instant now) {
        this.status = RecipeStatus.PENDING;
        this.submittedAt = now;
        this.updatedAt = now;
    }

    /** PENDING → DRAFT (AS 3.4). */
    public void markWithdrawn(Instant now) {
        this.status = RecipeStatus.DRAFT;
        this.updatedAt = now;
    }

    public Long getId() {
        return id;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public boolean isAuthoredBy(long userId) {
        return authorId != null && authorId == userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getCuisineId() {
        return cuisineId;
    }

    public void setCuisineId(Long cuisineId) {
        this.cuisineId = cuisineId;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public Integer getPrepTimeMinutes() {
        return toInteger(prepTimeMinutes);
    }

    public void setPrepTimeMinutes(Integer minutes) {
        this.prepTimeMinutes = toShort(minutes);
    }

    public Integer getCookTimeMinutes() {
        return toInteger(cookTimeMinutes);
    }

    public void setCookTimeMinutes(Integer minutes) {
        this.cookTimeMinutes = toShort(minutes);
    }

    public Integer getTotalTimeMinutes() {
        return toInteger(totalTimeMinutes);
    }

    public Integer getServings() {
        return toInteger(servings);
    }

    public void setServings(Integer servings) {
        this.servings = toShort(servings);
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public VideoPlatform getVideoPlatform() {
        return videoPlatform;
    }

    /** Both or neither ({@code chk_recipes_video}). */
    public void setVideo(String url, VideoPlatform platform) {
        boolean present = url != null && platform != null;
        this.videoUrl = present ? url : null;
        this.videoPlatform = present ? platform : null;
    }

    public RecipeStatus getStatus() {
        return status;
    }

    public int getLastWizardStep() {
        return lastWizardStep;
    }

    public void setLastWizardStep(int step) {
        this.lastWizardStep = (short) step;
    }

    public BigDecimal getRatingAvg() {
        return ratingAvg;
    }

    public int getReviewCount() {
        return reviewCount == null ? 0 : reviewCount;
    }

    public String getSourceName() {
        return sourceName;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public UUID getClientDraftId() {
        return clientDraftId;
    }

    public int getVersion() {
        return version;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    private static Integer toInteger(Short value) {
        return value == null ? null : value.intValue();
    }

    private static Short toShort(Integer value) {
        return value == null ? null : value.shortValue();
    }
}
