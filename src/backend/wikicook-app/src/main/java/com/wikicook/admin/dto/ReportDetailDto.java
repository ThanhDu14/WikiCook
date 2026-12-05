package com.wikicook.admin.dto;

import com.wikicook.admin.domain.ReportTargetType;
import java.time.Instant;

public record ReportDetailDto(
        long reportId,
        ReportTargetType targetType,
        long targetId,
        String status,
        String reason,
        String reporterDetails,
        String reporterDisplayName,
        Instant createdAt,
        long openReportCount,
        boolean autoQuarantined,
        ReportedTargetContextDto targetContext,
        SubjectViolationSummaryDto subjectHistory) {

    public record ReportedTargetContextDto(
            Long authorId,
            String authorDisplayName,
            Long recipeId,
            String recipeTitle,
            Short rating,
            String contentText,
            String mediaUrl,
            String currentVisibility) {
    }

    public record SubjectViolationSummaryDto(
            long warningCount,
            long suspensionCount,
            long openReportCount) {
    }
}
