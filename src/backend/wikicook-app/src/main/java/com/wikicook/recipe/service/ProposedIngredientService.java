package com.wikicook.recipe.service;

import com.wikicook.recipe.repository.IngredientCatalogRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Turns a typed ingredient name into a catalogue id (research R6): an APPROVED ingredient with the same normalized
 * name wins (edge "matches an existing name"); otherwise the author's own PROPOSED row is reused; otherwise a new
 * PROPOSED row is created ({@code kind = OTHER}, {@code proposed_by} = author). Spec 100 approves it.
 */
@Service
public class ProposedIngredientService {

    private final IngredientCatalogRepository catalog;

    public ProposedIngredientService(IngredientCatalogRepository catalog) {
        this.catalog = catalog;
    }

    /** The id this name stands for, creating a PROPOSED row if needed. Joins the caller's transaction. */
    @Transactional
    public long resolve(String name, long authorId) {
        String trimmed = name.strip();
        return findExisting(trimmed, authorId).orElseGet(() -> catalog.insertProposed(trimmed, authorId));
    }

    /** Like {@link #resolve} but never creates a row (used to compare a repeated save, research R3). */
    @Transactional(readOnly = true)
    public Optional<Long> findExisting(String name, long authorId) {
        String trimmed = name.strip();
        Optional<Long> approved = catalog.findApprovedByName(trimmed);
        return approved.isPresent() ? approved : catalog.findProposedByName(trimmed, authorId);
    }
}
