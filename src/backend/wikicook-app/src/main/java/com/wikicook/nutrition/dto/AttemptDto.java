package com.wikicook.nutrition.dto;

import java.time.Instant;

/** {@code Attempt} of contracts/openapi.yaml: one row of {@code ai_requests} (NFR-009). */
public record AttemptDto(Instant createdAt, String trigger, String outcome, boolean calledLlm, String reason,
                         String actorName) {
}
