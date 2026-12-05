package com.wikicook.recipe.repository;

import com.wikicook.recipe.domain.RecipeTag;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface RecipeTagRepository extends JpaRepository<RecipeTag, RecipeTag.Key> {

    List<RecipeTag> findByRecipeId(Long recipeId);

    @Modifying(flushAutomatically = true)
    @Transactional
    @Query("DELETE FROM RecipeTag t WHERE t.recipeId = :recipeId")
    int deleteByRecipeId(@Param("recipeId") Long recipeId);
}
