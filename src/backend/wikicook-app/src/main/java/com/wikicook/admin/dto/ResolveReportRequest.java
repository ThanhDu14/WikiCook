package com.wikicook.admin.dto;

import com.wikicook.admin.domain.ReportResolutionType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ResolveReportRequest(
        @NotNull ReportResolutionType action,
        @Size(max = 500) String reason,
        @Min(1) @Max(30) Integer suspensionDays) {
}
