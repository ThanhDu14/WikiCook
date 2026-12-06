package com.wikicook.recipe.service;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * What {@link RecipeValidator} needs to know about the ids of one document: which lookup rows exist, their
 * {@code tags.kind}, whether they are active, which units need a quantity, and which ingredients the author may use
 * (APPROVED, or their own PROPOSED). Built by {@code LookupQueryRepository} for exactly the ids in the document.
 */
public final class RecipeLookups {

    public enum TagKind {
        TAG, METHOD, EQUIPMENT
    }

    public record TagInfo(TagKind kind, boolean active) {
    }

    public record UnitInfo(boolean active, boolean requiresQuantity) {
    }

    private final Map<Long, Boolean> cuisines = new HashMap<>();
    private final Map<Long, Boolean> categories = new HashMap<>();
    private final Map<Long, TagInfo> tags = new HashMap<>();
    private final Map<Long, UnitInfo> units = new HashMap<>();
    private final Set<Long> usableIngredients = new HashSet<>();

    public RecipeLookups cuisine(long id, boolean active) {
        cuisines.put(id, active);
        return this;
    }

    public RecipeLookups category(long id, boolean active) {
        categories.put(id, active);
        return this;
    }

    public RecipeLookups tag(long id, TagKind kind, boolean active) {
        tags.put(id, new TagInfo(kind, active));
        return this;
    }

    public RecipeLookups unit(long id, boolean active, boolean requiresQuantity) {
        units.put(id, new UnitInfo(active, requiresQuantity));
        return this;
    }

    public RecipeLookups ingredient(long id) {
        usableIngredients.add(id);
        return this;
    }

    /** {@code null} = unknown id. */
    public Boolean cuisineActive(long id) {
        return cuisines.get(id);
    }

    public Boolean categoryActive(long id) {
        return categories.get(id);
    }

    public TagInfo tag(long id) {
        return tags.get(id);
    }

    public UnitInfo unit(long id) {
        return units.get(id);
    }

    public boolean ingredientUsable(long id) {
        return usableIngredients.contains(id);
    }
}
