package com.wikicook.nutrition.dto;

import java.util.List;

/** {@code EstimatePage} of contracts/openapi.yaml. */
public record AdminEstimatePageDto(List<AdminEstimateRowDto> items, int page, int size, long totalElements) {
}
