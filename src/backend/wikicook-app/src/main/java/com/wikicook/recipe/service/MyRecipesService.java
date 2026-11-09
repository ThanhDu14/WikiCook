package com.wikicook.recipe.service;

import com.wikicook.recipe.domain.RecipeStatus;
import com.wikicook.recipe.dto.IssueDto;
import com.wikicook.recipe.dto.MyRecipesPageDto;
import com.wikicook.recipe.repository.MyRecipesQueryRepository;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** "My recipes": the caller's recipes, 20 per page, most recently updated first (FR-031). */
@Service
public class MyRecipesService {

    public static final int PAGE_SIZE = 20;

    private final MyRecipesQueryRepository query;

    public MyRecipesService(MyRecipesQueryRepository query) {
        this.query = query;
    }

    /** {@code page} starts at 1; {@code status = null} lists every status. */
    @Transactional(readOnly = true)
    public MyRecipesPageDto list(long authorId, RecipeStatus status, int page) {
        if (page < 1) {
            throw RecipeException.validation(List.of(new IssueDto(6, "page", RecipeValidator.OUT_OF_RANGE)));
        }
        Map<RecipeStatus, Long> counts = query.counts(authorId);
        long total = status == null ? counts.values().stream().mapToLong(Long::longValue).sum() : counts.get(status);
        int totalPages = (int) ((total + PAGE_SIZE - 1) / PAGE_SIZE);
        return new MyRecipesPageDto(query.page(authorId, status, PAGE_SIZE, (page - 1) * PAGE_SIZE), page, totalPages,
                counts);
    }
}
