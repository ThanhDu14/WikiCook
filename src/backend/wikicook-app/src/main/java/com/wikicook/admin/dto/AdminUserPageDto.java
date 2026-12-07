package com.wikicook.admin.dto;

import java.util.List;

public record AdminUserPageDto(
        List<AdminUserListItemDto> items,
        long totalElements,
        int totalPages,
        int page,
        int size) {
}
