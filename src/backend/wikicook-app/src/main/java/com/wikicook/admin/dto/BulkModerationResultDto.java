package com.wikicook.admin.dto;

import java.util.List;

public record BulkModerationResultDto(
        int processedCount,
        List<ModerationResultDto> results) {
}
