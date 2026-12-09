package com.wikicook.collection.domain;

import java.time.Instant;

/** One row of {@code collections}. */
public record CollectionRow(long id, long userId, String name, boolean isDefault, Instant createdAt, Instant updatedAt) {
}
