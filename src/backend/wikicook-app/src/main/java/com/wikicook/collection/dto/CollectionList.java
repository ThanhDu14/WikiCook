package com.wikicook.collection.dto;

import java.util.List;

public record CollectionList(List<CollectionSummary> items, Limits limits) {

    public record Limits(int maxCollections, int maxPerCollection, int maxSaved) {
    }
}
