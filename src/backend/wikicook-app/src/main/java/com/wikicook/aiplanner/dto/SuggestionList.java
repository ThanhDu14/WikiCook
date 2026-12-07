package com.wikicook.aiplanner.dto;

import java.util.List;

/** At most five suggestions for a slot, ranked by research R15 (openapi {@code SuggestionList}). */
public record SuggestionList(List<Suggestion> items) {
}
