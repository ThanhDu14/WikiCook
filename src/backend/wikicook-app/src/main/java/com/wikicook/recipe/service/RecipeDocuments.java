package com.wikicook.recipe.service;

import com.wikicook.recipe.domain.MediaRole;
import com.wikicook.recipe.domain.Recipe;
import com.wikicook.recipe.domain.RecipeIngredient;
import com.wikicook.recipe.domain.RecipeMedia;
import com.wikicook.recipe.domain.RecipeTag;
import com.wikicook.recipe.dto.IssueDto;
import com.wikicook.recipe.dto.RecipeDraftDto;
import com.wikicook.recipe.dto.RecipeDraftDto.IngredientRowDto;
import com.wikicook.recipe.dto.RecipeDraftDto.VideoDto;
import com.wikicook.recipe.dto.RecipeDraftInput;
import com.wikicook.recipe.dto.RecipeDraftInput.GeneralInput;
import com.wikicook.recipe.dto.RecipeDraftInput.IngredientRowInput;
import com.wikicook.recipe.dto.RecipeDraftInput.StepInput;
import com.wikicook.recipe.dto.RecipeDraftInput.VideoInput;
import com.wikicook.recipe.repository.IngredientCatalogRepository;
import com.wikicook.recipe.repository.IngredientCatalogRepository.NameAndStatus;
import com.wikicook.recipe.repository.LookupQueryRepository;
import com.wikicook.recipe.repository.RecipeIngredientRepository;
import com.wikicook.recipe.repository.RecipeMediaRepository;
import com.wikicook.recipe.repository.RecipeStepRepository;
import com.wikicook.recipe.repository.RecipeTagRepository;
import com.wikicook.recipe.service.RecipeLookups.TagInfo;
import com.wikicook.recipe.service.RecipeLookups.TagKind;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Reads the stored wizard document of a recipe back into the contract shapes, and gathers the lookup facts the
 * validator needs for a document (research R1, R5). Shared by the draft and lifecycle services.
 */
@Component
public class RecipeDocuments {

    private final RecipeIngredientRepository ingredients;
    private final RecipeStepRepository steps;
    private final RecipeTagRepository tags;
    private final RecipeMediaRepository media;
    private final LookupQueryRepository lookupQueries;
    private final IngredientCatalogRepository catalog;
    private final RecipeValidator validator;

    public RecipeDocuments(RecipeIngredientRepository ingredients, RecipeStepRepository steps, RecipeTagRepository tags,
                           RecipeMediaRepository media, LookupQueryRepository lookupQueries,
                           IngredientCatalogRepository catalog, RecipeValidator validator) {
        this.ingredients = ingredients;
        this.steps = steps;
        this.tags = tags;
        this.media = media;
        this.lookupQueries = lookupQueries;
        this.catalog = catalog;
        this.validator = validator;
    }

    /** The stored document with what is needed to answer and to validate it. */
    public record Stored(RecipeDraftInput input, RecipeLookups lookups, Optional<RecipeMedia> cover,
                         Map<Long, NameAndStatus> names) {

        public boolean hasCover() {
            return cover.isPresent();
        }
    }

    public Stored load(Recipe recipe) {
        List<RecipeIngredient> rows = ingredients.findByRecipeIdOrderByPosition(recipe.getId());
        List<Long> tagIds = tags.findByRecipeId(recipe.getId()).stream().map(RecipeTag::getTagId).sorted().toList();
        Set<Long> unitIds = new LinkedHashSet<>();
        Set<Long> ingredientIds = new LinkedHashSet<>();
        rows.forEach(row -> {
            unitIds.add(row.getUnitId());
            ingredientIds.add(row.getIngredientId());
        });
        RecipeLookups lookups = lookupQueries.lookupsFor(optional(recipe.getCuisineId()),
                optional(recipe.getCategoryId()), tagIds, unitIds, ingredientIds, authorOf(recipe));

        List<Long> methodIds = new ArrayList<>();
        List<Long> tagOnlyIds = new ArrayList<>();
        List<Long> equipmentIds = new ArrayList<>();
        for (long tagId : tagIds) {
            TagInfo info = lookups.tag(tagId);
            if (info == null) {
                continue;
            }
            (info.kind() == TagKind.METHOD ? methodIds : info.kind() == TagKind.TAG ? tagOnlyIds : equipmentIds)
                    .add(tagId);
        }
        GeneralInput general = new GeneralInput(recipe.getTitle(), recipe.getDescription(), recipe.getCuisineId(),
                recipe.getCategoryId(), methodIds, tagOnlyIds, recipe.getDifficulty(), recipe.getPrepTimeMinutes(),
                recipe.getCookTimeMinutes(), recipe.getServings());
        List<IngredientRowInput> rowInputs = rows.stream()
                .map(row -> new IngredientRowInput(row.getGroupName(), row.getIngredientId(), null,
                        row.getAmountText() == null ? "" : row.getAmountText(), row.getUnitId(), row.getNote(),
                        row.isOptional()))
                .toList();
        List<StepInput> stepInputs = steps.findByRecipeIdOrderByPosition(recipe.getId()).stream()
                .map(step -> new StepInput(step.getContent(), step.getTimerSeconds())).toList();
        VideoInput video = recipe.getVideoUrl() == null ? null : new VideoInput(recipe.getVideoUrl());
        RecipeDraftInput input = new RecipeDraftInput(recipe.getVersion(), recipe.getLastWizardStep(), general,
                rowInputs, equipmentIds, stepInputs, video);
        return new Stored(input, lookups, media.findByRecipeIdAndRole(recipe.getId(), MediaRole.COVER),
                catalog.namesOf(ingredientIds));
    }

    /** Submit-level issues of the stored document (FR-012). */
    public List<IssueDto> issues(Stored stored) {
        return validator.submitIssues(stored.input(), stored.lookups(), stored.hasCover());
    }

    public RecipeDraftDto toDto(Recipe recipe) {
        return toDto(recipe, load(recipe));
    }

    public RecipeDraftDto toDto(Recipe recipe, Stored stored) {
        RecipeDraftInput input = stored.input();
        List<IngredientRowDto> rows = input.ingredients().stream().map(row -> {
            NameAndStatus name = stored.names().get(row.ingredientId());
            return new IngredientRowDto(row.groupName(), row.ingredientId(), null, row.quantityText(), row.unitId(),
                    row.note(), row.isOptional(), name == null ? null : name.name(), name != null && name.proposed());
        }).toList();
        VideoDto video = recipe.getVideoUrl() == null ? null
                : new VideoDto(recipe.getVideoUrl(), recipe.getVideoPlatform());
        return new RecipeDraftDto(recipe.getId(), recipe.getStatus(), recipe.getVersion(), recipe.getLastWizardStep(),
                stored.cover().map(RecipeMedia::publicUrl).orElse(null), input.general(), rows, input.equipmentIds(),
                input.steps(), video, issues(stored), recipe.getUpdatedAt());
    }

    /** Lookup facts for the ids of an incoming document. */
    public RecipeLookups lookupsFor(RecipeDraftInput doc, long authorId) {
        GeneralInput g = doc.general();
        Set<Long> tagIds = new LinkedHashSet<>(g.methodIds());
        tagIds.addAll(g.tagIds());
        tagIds.addAll(doc.equipmentIds());
        Set<Long> unitIds = new LinkedHashSet<>();
        Set<Long> ingredientIds = new LinkedHashSet<>();
        for (IngredientRowInput row : doc.ingredients()) {
            if (row.unitId() != null) {
                unitIds.add(row.unitId());
            }
            if (row.ingredientId() != null) {
                ingredientIds.add(row.ingredientId());
            }
        }
        return lookupQueries.lookupsFor(optional(g.cuisineId()), optional(g.categoryId()), tagIds, unitIds,
                ingredientIds, authorId);
    }

    private static long authorOf(Recipe recipe) {
        return Objects.requireNonNullElse(recipe.getAuthorId(), 0L);
    }

    private static List<Long> optional(Long id) {
        return id == null ? List.of() : List.of(id);
    }
}
