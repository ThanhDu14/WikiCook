package com.wikicook.admin.dto;

import java.util.List;

public record ModerationQueuePageDto(
        List<ModerationQueueItemDto> items,
        long totalElements,
        int totalPages,
        int page,
        int size) {
}
