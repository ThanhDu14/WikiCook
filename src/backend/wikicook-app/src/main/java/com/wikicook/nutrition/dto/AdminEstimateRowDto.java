package com.wikicook.nutrition.dto;

import java.time.Instant;

/** {@code EstimateRow} of contracts/openapi.yaml: one published recipe in the administrator's list (FR-023). */
public record AdminEstimateRowDto(
        long recipeId,
        String title,
        String status,
        Integer kcal,
        Instant lastAttemptAt,
        String lastOutcome,
        String lastReason,
        String hiddenReason,
        boolean queued) {
}
