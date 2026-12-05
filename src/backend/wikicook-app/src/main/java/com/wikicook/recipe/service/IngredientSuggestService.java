package com.wikicook.recipe.service;

import com.wikicook.recipe.dto.IngredientSuggestionDto;
import com.wikicook.recipe.dto.IssueDto;
import com.wikicook.recipe.repository.IngredientCatalogRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Ingredient search while typing in step 2 (FR-007). */
@Service
public class IngredientSuggestService {

    public static final int QUERY_MAX = 100;

    private final IngredientCatalogRepository catalog;

    public IngredientSuggestService(IngredientCatalogRepository catalog) {
        this.catalog = catalog;
    }

    @Transactional(readOnly = true)
    public List<IngredientSuggestionDto> suggest(String q, long userId) {
        if (q == null || q.isBlank()) {
            throw RecipeException.validation(List.of(new IssueDto(2, "q", RecipeValidator.REQUIRED)));
        }
        if (q.length() > QUERY_MAX) {
            throw RecipeException.validation(List.of(new IssueDto(2, "q", RecipeValidator.TOO_LONG)));
        }
        return catalog.suggest(q, userId);
    }
}
