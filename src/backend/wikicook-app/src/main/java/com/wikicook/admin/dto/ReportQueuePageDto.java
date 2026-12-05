package com.wikicook.admin.dto;

import java.util.List;

public record ReportQueuePageDto(
        List<ReportQueueItemDto> items,
        long totalElements,
        int totalPages,
        int page,
        int size) {
}
