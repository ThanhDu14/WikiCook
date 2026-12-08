package com.wikicook.admin.dto;

import java.time.Instant;

public record ModerationQueueItemDto(
        long id,
        String title,
        Long authorId,
        String authorDisplayName,
        String cuisineName,
        String categoryName,
        String coverImageUrl,
        Instant submittedAt,
        int version,
        Long pendingRevisionId,
        Integer pendingRevisionVersion,
        boolean resubmitted,
        boolean ownSubmission) {
}
