package com.wikicook.recipe.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/** Body of {@code POST /recipes}: the UUID the wizard generated, so a repeated create is harmless (FR-022). */
public record CreateDraftRequest(@NotNull UUID clientDraftId) {
}
