package com.wikicook.recipe.service;

import com.wikicook.recipe.dto.EditorOptionsDto;
import com.wikicook.recipe.repository.LookupQueryRepository;
import com.wikicook.recipe.service.RecipeLookups.TagKind;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Option lists for the wizard selects (FR-005). */
@Service
public class EditorOptionsService {

    private final LookupQueryRepository lookups;

    public EditorOptionsService(LookupQueryRepository lookups) {
        this.lookups = lookups;
    }

    @Transactional(readOnly = true)
    public EditorOptionsDto options() {
        return new EditorOptionsDto(lookups.activeCuisines(), lookups.activeCategories(),
                lookups.activeTags(TagKind.METHOD), lookups.activeTags(TagKind.TAG),
                lookups.activeTags(TagKind.EQUIPMENT), lookups.activeUnits());
    }
}
