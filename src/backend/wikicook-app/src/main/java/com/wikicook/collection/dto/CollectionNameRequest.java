package com.wikicook.collection.dto;

import jakarta.validation.constraints.NotNull;

/** Length (1-50 after trimming) is checked by the service so the answer is the 080 code, not a generic 400. */
public record CollectionNameRequest(@NotNull String name) {
}
