package com.wikicook.admin.dto;

import java.time.Instant;

public record ModerationResultDto(
        long recipeId,
        String newStatus,
        int newVersion,
        Instant decidedAt) {
}
