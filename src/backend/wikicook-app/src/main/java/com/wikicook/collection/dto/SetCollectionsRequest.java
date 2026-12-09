package com.wikicook.collection.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record SetCollectionsRequest(@NotNull @Size(max = 50) List<Long> collectionIds) {
}
