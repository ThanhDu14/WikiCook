package com.wikicook.recipe.dto;

/**
 * One problem of the document (contract {@code Issue}): {@code step} is the wizard step that fixes it, {@code field}
 * the path in the document (e.g. {@code ingredients[2].unitId}, {@code cover}).
 */
public record IssueDto(int step, String field, String code) {
}
