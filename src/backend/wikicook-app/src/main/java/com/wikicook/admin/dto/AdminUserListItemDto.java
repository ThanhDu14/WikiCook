package com.wikicook.admin.dto;

import java.time.Instant;

public record AdminUserListItemDto(
        long id,
        String displayName,
        String maskedEmail,
        String role,
        String status,
        Instant activeSanctionEndsAt,
        Instant createdAt,
        long publishedRecipeCount) {
}
