package com.wikicook.recipe.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** {@code recipe_steps}: one cooking step, {@code position} from array order; replaced as a set on save. */
@Entity
@Table(name = "recipe_steps")
public class RecipeStep {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "recipe_id", nullable = false, updatable = false)
    private Long recipeId;

    @Column(name = "position", nullable = false)
    private short position;

    @Column(name = "title", length = 100)
    private String title;

    @Column(name = "content", length = 3000)
    private String content;

    @Column(name = "timer_seconds")
    private Integer timerSeconds;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected RecipeStep() {
    }

    public RecipeStep(long recipeId, int position, String content, Integer timerSeconds, Instant now) {
        this.recipeId = recipeId;
        this.position = (short) position;
        this.content = content;
        this.timerSeconds = timerSeconds;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public Long getId() {
        return id;
    }

    public Long getRecipeId() {
        return recipeId;
    }

    public int getPosition() {
        return position;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public Integer getTimerSeconds() {
        return timerSeconds;
    }
}
