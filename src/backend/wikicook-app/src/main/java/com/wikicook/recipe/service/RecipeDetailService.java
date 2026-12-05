package com.wikicook.recipe.service;

import com.wikicook.recipe.domain.Difficulty;
import com.wikicook.recipe.domain.RecipeStatus;
import com.wikicook.recipe.domain.VideoPlatform;
import com.wikicook.recipe.dto.EditorOptionsDto.LookupOptionDto;
import com.wikicook.recipe.dto.RecipeDetailDto;
import com.wikicook.recipe.dto.RecipeDetailDto.AuthorDto;
import com.wikicook.recipe.dto.RecipeDetailDto.IngredientGroupDto;
import com.wikicook.recipe.dto.RecipeDetailDto.IngredientItemDto;
import com.wikicook.recipe.dto.RecipeDetailDto.SourceDto;
import com.wikicook.recipe.dto.RecipeDetailDto.StepDto;
import com.wikicook.recipe.dto.RecipeDetailDto.UnitDto;
import com.wikicook.recipe.dto.RecipeDetailDto.VideoDto;
import com.wikicook.recipe.repository.RecipeDetailQueryRepository;
import com.wikicook.recipe.repository.RecipeDetailQueryRepository.Header;
import com.wikicook.recipe.repository.RecipeDetailQueryRepository.IngredientRow;
import com.wikicook.recipe.repository.RecipeDetailQueryRepository.TagRow;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The detail page read (research R12): a PUBLISHED recipe for anyone, guests included; any other status only for its
 * author; everyone else gets the same 404 as for a missing id (NFR-004).
 */
@Service
public class RecipeDetailService {

    /** Shown when a recipe has neither an author account nor a source (e.g. seed data). */
    public static final String DEFAULT_AUTHOR = "WikiCook";

    private final RecipeDetailQueryRepository query;

    public RecipeDetailService(RecipeDetailQueryRepository query) {
        this.query = query;
    }

    @Transactional(readOnly = true)
    public RecipeDetailDto detail(long recipeId, Optional<Long> viewerId) {
        Header h = query.header(recipeId).orElseThrow(RecipeException::notFound);
        boolean owner = h.authorId() != null && viewerId.isPresent() && viewerId.get().equals(h.authorId());
        RecipeStatus status = RecipeStatus.valueOf(h.status());
        if (status != RecipeStatus.PUBLISHED && !owner) {
            throw RecipeException.notFound();
        }
        List<LookupOptionDto> methods = new ArrayList<>();
        List<LookupOptionDto> tags = new ArrayList<>();
        List<LookupOptionDto> equipment = new ArrayList<>();
        for (TagRow tag : query.tags(recipeId)) {
            LookupOptionDto option = new LookupOptionDto(tag.id(), tag.slug(), tag.name());
            switch (tag.kind()) {
                case "METHOD" -> methods.add(option);
                case "EQUIPMENT" -> equipment.add(option);
                default -> tags.add(option);
            }
        }
        Map<Long, List<String>> images = query.stepImages(recipeId);
        List<StepDto> steps = query.steps(recipeId).stream()
                .map(s -> new StepDto(s.position(), s.title(), s.content(), s.timerSeconds(),
                        images.getOrDefault(s.id(), List.of())))
                .toList();
        String authorName = h.authorName() != null ? h.authorName()
                : h.sourceName() != null ? h.sourceName() : DEFAULT_AUTHOR;
        return new RecipeDetailDto(h.id(), status, h.title(), h.description(), h.coverUrl(), h.cuisine(), h.category(),
                methods, tags, equipment, h.difficulty() == null ? null : Difficulty.valueOf(h.difficulty()),
                h.prep(), h.cook(), h.total(), h.servings(), h.reviewCount() == 0 ? null : plain(h.ratingAvg()),
                h.reviewCount(), groups(query.ingredients(recipeId)), steps,
                h.videoUrl() == null ? null : new VideoDto(h.videoUrl(), VideoPlatform.valueOf(h.videoPlatform())),
                new AuthorDto(h.authorId(), authorName),
                h.sourceName() == null ? null : new SourceDto(h.sourceName(), h.sourceUrl()),
                h.publishedAt(), owner);
    }

    /** Rows without a group first ({@code name = null}), then groups in order of first appearance. */
    static List<IngredientGroupDto> groups(List<IngredientRow> rows) {
        Map<String, List<IngredientItemDto>> byGroup = new LinkedHashMap<>();
        byGroup.put(null, new ArrayList<>());
        for (IngredientRow row : rows) {
            String group = row.groupName() == null || row.groupName().isBlank() ? null : row.groupName();
            byGroup.computeIfAbsent(group, g -> new ArrayList<>()).add(new IngredientItemDto(row.ingredientId(),
                    row.name(), plain(row.quantity()), new UnitDto(row.unitCode(), row.unitName()), row.amountText(),
                    row.note(), row.optional()));
        }
        List<IngredientGroupDto> groups = new ArrayList<>();
        byGroup.forEach((name, items) -> {
            if (!items.isEmpty()) {
                groups.add(new IngredientGroupDto(name, items));
            }
        });
        return groups;
    }

    /** {@code 500.000} → {@code 500}, never {@code 5E+2}. */
    static BigDecimal plain(BigDecimal value) {
        if (value == null) {
            return null;
        }
        BigDecimal stripped = value.stripTrailingZeros();
        return stripped.scale() < 0 ? stripped.setScale(0) : stripped;
    }
}
