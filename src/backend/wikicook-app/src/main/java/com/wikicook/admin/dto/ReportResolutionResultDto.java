package com.wikicook.admin.dto;

import com.wikicook.admin.domain.ReportTargetType;
import java.time.Instant;

public record ReportResolutionResultDto(
        long reportId,
        ReportTargetType targetType,
        long targetId,
        String reportStatus,
        int batchResolvedCount,
        Instant handledAt) {
}
