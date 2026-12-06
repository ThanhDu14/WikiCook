package com.wikicook.recipe.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/** {@code recipe_tags}: methods, tags and equipment of a recipe together (research R8). */
@Entity
@Table(name = "recipe_tags")
@IdClass(RecipeTag.Key.class)
public class RecipeTag {

    @Id
    @Column(name = "recipe_id", nullable = false)
    private Long recipeId;

    @Id
    @Column(name = "tag_id", nullable = false)
    private Long tagId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected RecipeTag() {
    }

    public RecipeTag(long recipeId, long tagId, Instant now) {
        this.recipeId = recipeId;
        this.tagId = tagId;
        this.createdAt = now;
    }

    public Long getRecipeId() {
        return recipeId;
    }

    public Long getTagId() {
        return tagId;
    }

    /** Composite key of {@link RecipeTag}. */
    public static class Key implements Serializable {

        private Long recipeId;
        private Long tagId;

        public Key() {
        }

        public Key(Long recipeId, Long tagId) {
            this.recipeId = recipeId;
            this.tagId = tagId;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Key key && Objects.equals(recipeId, key.recipeId)
                    && Objects.equals(tagId, key.tagId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(recipeId, tagId);
        }
    }
}
