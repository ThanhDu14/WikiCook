package com.wikicook.admin.dto;

import java.time.Instant;
import java.util.List;

public record AdminUserDossierDto(
        long id,
        String displayName,
        String maskedEmail,
        String role,
        String status,
        boolean emailVerified,
        Instant createdAt,
        long publishedRecipeCount,
        long reviewCount,
        long openReportCount,
        long warningCount,
        List<InfractionHistoryItemDto> history) {

    public record InfractionHistoryItemDto(
            String entryType,
            String kindOrAction,
            String reason,
            Instant occurredAt,
            Instant endsAt,
            Instant liftedAt,
            String liftReason) {
    }
}
