package com.wikicook.admin.dto;

import com.wikicook.admin.domain.ReportTargetType;
import java.time.Instant;

public record ReportQueueItemDto(
        long reportId,
        ReportTargetType targetType,
        long targetId,
        String targetSnippet,
        String reason,
        String reporterDisplayName,
        Instant createdAt,
        long openReportCount,
        boolean autoQuarantined) {
}
