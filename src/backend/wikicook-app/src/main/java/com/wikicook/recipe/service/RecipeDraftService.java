package com.wikicook.recipe.service;

import com.wikicook.recipe.domain.Recipe;
import com.wikicook.recipe.domain.RecipeIngredient;
import com.wikicook.recipe.domain.RecipeStatus;
import com.wikicook.recipe.domain.RecipeStatusHistory;
import com.wikicook.recipe.domain.RecipeStep;
import com.wikicook.recipe.domain.RecipeTag;
import com.wikicook.recipe.dto.IssueDto;
import com.wikicook.recipe.dto.RecipeDraftDto;
import com.wikicook.recipe.dto.RecipeDraftInput;
import com.wikicook.recipe.dto.RecipeDraftInput.GeneralInput;
import com.wikicook.recipe.dto.RecipeDraftInput.IngredientRowInput;
import com.wikicook.recipe.dto.RecipeDraftInput.StepInput;
import com.wikicook.recipe.repository.RecipeIngredientRepository;
import com.wikicook.recipe.repository.RecipeRepository;
import com.wikicook.recipe.repository.RecipeStatusHistoryRepository;
import com.wikicook.recipe.repository.RecipeStepRepository;
import com.wikicook.recipe.repository.RecipeTagRepository;
import com.wikicook.recipe.service.VideoLinkParser.VideoLink;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Create, load and save the wizard document (research R1–R3). A save replaces ingredients, steps and tag links in one
 * transaction, takes positions from array order, keeps the typed quantity in {@code amount_text} and the parsed value
 * in {@code quantity}, and refuses a stale {@code version} unless the content is the same (409 with the server copy).
 */
@Service
public class RecipeDraftService {

    private final RecipeRepository recipes;
    private final RecipeIngredientRepository ingredients;
    private final RecipeStepRepository steps;
    private final RecipeTagRepository tags;
    private final RecipeStatusHistoryRepository history;
    private final RecipeDocuments documents;
    private final RecipeValidator validator;
    private final ProposedIngredientService proposed;
    private final QuantityParser quantities;
    private final VideoLinkParser videos;
    private final Clock clock;

    public RecipeDraftService(RecipeRepository recipes, RecipeIngredientRepository ingredients,
                              RecipeStepRepository steps, RecipeTagRepository tags,
                              RecipeStatusHistoryRepository history, RecipeDocuments documents,
                              RecipeValidator validator, ProposedIngredientService proposed, QuantityParser quantities,
                              VideoLinkParser videos, Clock clock) {
        this.recipes = recipes;
        this.ingredients = ingredients;
        this.steps = steps;
        this.tags = tags;
        this.history = history;
        this.documents = documents;
        this.validator = validator;
        this.proposed = proposed;
        this.quantities = quantities;
        this.videos = videos;
        this.clock = clock;
    }

    /** {@code created = false}: the same author sent this {@code clientDraftId} before (FR-022). */
    public record Created(RecipeDraftDto draft, boolean created) {
    }

    @Transactional
    public Created create(long authorId, UUID clientDraftId) {
        Optional<Recipe> existing = recipes.findByAuthorIdAndClientDraftId(authorId, clientDraftId);
        if (existing.isPresent()) {
            return new Created(documents.toDto(existing.get()), false);
        }
        Instant now = clock.instant();
        boolean inserted = recipes.insertIfAbsent(authorId, clientDraftId, now) == 1;
        Recipe recipe = recipes.findByAuthorIdAndClientDraftId(authorId, clientDraftId).orElseThrow();
        if (inserted) {
            history.save(new RecipeStatusHistory(recipe.getId(), null, RecipeStatus.DRAFT, authorId, now));
        }
        return new Created(documents.toDto(recipe), inserted);
    }

    @Transactional(readOnly = true)
    public RecipeDraftDto load(long recipeId, long authorId) {
        return documents.toDto(owned(recipeId, authorId));
    }

    @Transactional
    public RecipeDraftDto save(long recipeId, long authorId, RecipeDraftInput doc) {
        Recipe recipe = owned(recipeId, authorId);
        if (!recipe.getStatus().editableByAuthor()) {
            throw RecipeException.notEditable();
        }
        List<IssueDto> errors = validator.saveErrors(doc, documents.lookupsFor(doc, authorId));
        if (!errors.isEmpty()) {
            throw RecipeException.validation(errors);
        }
        if (doc.version() != recipe.getVersion()) {
            RecipeDocuments.Stored stored = documents.load(recipe);
            if (sameContent(doc, stored.input(), authorId)) {
                return documents.toDto(recipe, stored);
            }
            throw RecipeException.versionConflict(documents.toDto(recipe, stored));
        }
        apply(recipe, doc, authorId);
        recipes.saveAndFlush(recipe);
        return documents.toDto(recipe);
    }

    /** The recipe if {@code authorId} wrote it; otherwise the same 404 as a missing id (NFR-004). */
    Recipe owned(long recipeId, long authorId) {
        return recipes.findById(recipeId).filter(r -> r.isAuthoredBy(authorId)).orElseThrow(RecipeException::notFound);
    }

    private void apply(Recipe recipe, RecipeDraftInput doc, long authorId) {
        Instant now = clock.instant();
        GeneralInput g = doc.general();
        recipe.setTitle(blankToNull(g.title()));
        recipe.setDescription(blankToNull(g.description()));
        recipe.setCuisineId(g.cuisineId());
        recipe.setCategoryId(g.categoryId());
        recipe.setDifficulty(g.difficulty());
        recipe.setPrepTimeMinutes(g.prepTimeMinutes());
        recipe.setCookTimeMinutes(g.cookTimeMinutes());
        recipe.setServings(g.servings());
        Optional<VideoLink> video = Optional.ofNullable(doc.videoUrl()).flatMap(videos::parse);
        recipe.setVideo(video.map(VideoLink::url).orElse(null), video.map(VideoLink::platform).orElse(null));
        recipe.setLastWizardStep(doc.lastWizardStep());
        recipe.touch(now);

        long id = recipe.getId();
        ingredients.deleteByRecipeId(id);
        steps.deleteByRecipeId(id);
        tags.deleteByRecipeId(id);
        List<IngredientRowInput> rows = doc.ingredients();
        for (int i = 0; i < rows.size(); i++) {
            IngredientRowInput row = rows.get(i);
            long ingredientId = row.ingredientId() != null ? row.ingredientId()
                    : proposed.resolve(row.proposedName(), authorId);
            BigDecimal quantity = quantities.parse(row.quantityText()).value();
            ingredients.save(new RecipeIngredient(id, i + 1, blankToNull(row.groupName()), ingredientId, quantity,
                    row.unitId(), blankToNull(strip(row.quantityText())), blankToNull(row.note()), row.isOptional(),
                    now));
        }
        for (long tagId : tagIds(doc)) {
            tags.save(new RecipeTag(id, tagId, now));
        }
        List<StepInput> stepInputs = doc.steps();
        for (int i = 0; i < stepInputs.size(); i++) {
            StepInput step = stepInputs.get(i);
            steps.save(new RecipeStep(id, i + 1, blankToNull(step.content()), step.timerSeconds(), now));
        }
    }

    /** Methods, tags and equipment share {@code recipe_tags}; a repeated id is stored once. */
    private static Set<Long> tagIds(RecipeDraftInput doc) {
        Set<Long> ids = new LinkedHashSet<>(doc.general().methodIds());
        ids.addAll(doc.general().tagIds());
        ids.addAll(doc.equipmentIds());
        return ids;
    }

    /**
     * "The same change twice" (research R3): equal after the normalization a save applies. A proposed name counts
     * as the catalogue row it would resolve to; a name with no row yet is new content.
     */
    private boolean sameContent(RecipeDraftInput incoming, RecipeDraftInput stored, long authorId) {
        Optional<Canonical> mine = Canonical.of(incoming, name -> proposed.findExisting(name, authorId), videos);
        return mine.isPresent() && mine.equals(Canonical.of(stored, name -> Optional.empty(), videos));
    }

    /** Comparable form of a document; tag lists are sets because {@code recipe_tags} has no order. */
    private record Canonical(String title, String description, Long cuisineId, Long categoryId, Set<Long> methodIds,
                             Set<Long> tagIds, Object difficulty, Integer prep, Integer cook, Integer servings,
                             int lastWizardStep, List<List<Object>> ingredients, Set<Long> equipmentIds,
                             List<List<Object>> steps, String videoUrl) {

        static Optional<Canonical> of(RecipeDraftInput doc, Function<String, Optional<Long>> resolver,
                                      VideoLinkParser videos) {
            List<List<Object>> rows = new ArrayList<>();
            for (IngredientRowInput row : doc.ingredients()) {
                Long id = row.ingredientId();
                if (id == null) {
                    Optional<Long> resolved = resolver.apply(row.proposedName());
                    if (resolved.isEmpty()) {
                        return Optional.empty();
                    }
                    id = resolved.get();
                }
                rows.add(java.util.Arrays.asList(blankToNull(row.groupName()), id,
                        blankToNull(strip(row.quantityText())), row.unitId(), blankToNull(row.note()),
                        row.isOptional()));
            }
            List<List<Object>> stepRows = doc.steps().stream()
                    .map(s -> java.util.Arrays.<Object>asList(blankToNull(s.content()), s.timerSeconds())).toList();
            GeneralInput g = doc.general();
            String video = Optional.ofNullable(doc.videoUrl()).flatMap(videos::parse).map(VideoLink::url).orElse(null);
            return Optional.of(new Canonical(blankToNull(g.title()), blankToNull(g.description()), g.cuisineId(),
                    g.categoryId(), Set.copyOf(g.methodIds()), Set.copyOf(g.tagIds()), g.difficulty(),
                    g.prepTimeMinutes(), g.cookTimeMinutes(), g.servings(), doc.lastWizardStep(), rows,
                    Set.copyOf(doc.equipmentIds()), stepRows, video));
        }
    }

    private static String strip(String value) {
        return value == null ? null : value.strip();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
