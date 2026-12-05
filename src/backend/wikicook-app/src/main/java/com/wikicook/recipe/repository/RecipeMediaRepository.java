package com.wikicook.recipe.repository;

import com.wikicook.recipe.domain.MediaRole;
import com.wikicook.recipe.domain.RecipeMedia;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecipeMediaRepository extends JpaRepository<RecipeMedia, Long> {

    /** The cover; at most one per recipe ({@code uq_recipe_media_cover}). */
    Optional<RecipeMedia> findByRecipeIdAndRole(Long recipeId, MediaRole role);
}
