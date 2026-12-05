package com.wikicook.recipe.repository;

import com.wikicook.recipe.domain.RecipeIngredient;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface RecipeIngredientRepository extends JpaRepository<RecipeIngredient, Long> {

    List<RecipeIngredient> findByRecipeIdOrderByPosition(Long recipeId);

    /** Bulk delete, run at once so the new rows can reuse the positions (UNIQUE recipe_id, position). */
    @Modifying(flushAutomatically = true)
    @Transactional
    @Query("DELETE FROM RecipeIngredient r WHERE r.recipeId = :recipeId")
    int deleteByRecipeId(@Param("recipeId") Long recipeId);
}
