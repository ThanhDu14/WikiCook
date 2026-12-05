package com.wikicook.recipe.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wikicook.recipe.domain.Difficulty;
import com.wikicook.recipe.domain.RecipeStatus;
import com.wikicook.recipe.domain.VideoPlatform;
import com.wikicook.recipe.dto.EditorOptionsDto.LookupOptionDto;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Content of the recipe detail page owned by 060 (contract {@code RecipeDetail}, research R12). Blocks of other specs
 * (nutrition, reviews, save, plan, shopping, cooking mode) are mounted by their owners and not included here.
 */
public record RecipeDetailDto(
        long id,
        RecipeStatus status,
        String title,
        String description,
        String coverImageUrl,
        LookupOptionDto cuisine,
        LookupOptionDto category,
        List<LookupOptionDto> methods,
        List<LookupOptionDto> tags,
        List<LookupOptionDto> equipment,
        Difficulty difficulty,
        Integer prepTimeMinutes,
        Integer cookTimeMinutes,
        Integer totalTimeMinutes,
        Integer servings,
        BigDecimal ratingAvg,
        int reviewCount,
        List<IngredientGroupDto> ingredientGroups,
        List<StepDto> steps,
        VideoDto video,
        AuthorDto author,
        SourceDto source,
        Instant publishedAt,
        @JsonProperty("isOwner") boolean isOwner) {

    /** {@code name = null}: rows without a group, always first. */
    public record IngredientGroupDto(String name, List<IngredientItemDto> items) {
    }

    public record IngredientItemDto(long ingredientId, String name, BigDecimal quantity, UnitDto unit,
                                    String amountText, String note, boolean optional) {
    }

    public record UnitDto(String code, String name) {
    }

    public record StepDto(int position, String title, String content, Integer timerSeconds, List<String> imageUrls) {
    }

    public record VideoDto(String url, VideoPlatform platform) {
    }

    public record AuthorDto(Long id, String displayName) {
    }

    /** Attribution for imported recipes; must be shown (scraper README). */
    public record SourceDto(String name, String url) {
    }
}
