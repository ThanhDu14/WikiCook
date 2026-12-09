package com.wikicook.collection.dto;

import java.util.List;

/** @param collectionIds the non-default collections that hold the recipe */
public record SavedStatus(long recipeId, boolean saved, List<Long> collectionIds) {
}
