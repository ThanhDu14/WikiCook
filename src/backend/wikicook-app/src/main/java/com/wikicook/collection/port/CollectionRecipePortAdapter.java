package com.wikicook.collection.port;

import com.wikicook.collection.repository.CollectionRecipeRepository;
import com.wikicook.mealplan.port.CollectionRecipePort;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * 080's side of 030's port (research R8): every recipe the user saved, i.e. the items of "Đã lưu". Being a component
 * of the application it makes {@code DefaultPortsConfig}'s no-op back off. The picker keeps only published recipes, so
 * items that are no longer available are never offered (FR-026).
 */
@Component
public class CollectionRecipePortAdapter implements CollectionRecipePort {

    private final CollectionRecipeRepository items;

    public CollectionRecipePortAdapter(CollectionRecipeRepository items) {
        this.items = items;
    }

    @Override
    public Set<Long> savedRecipeIds(long userId) {
        return items.savedRecipeIds(userId);
    }
}
