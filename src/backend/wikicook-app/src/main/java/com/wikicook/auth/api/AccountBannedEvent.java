package com.wikicook.auth.api;

/**
 * Published synchronously inside {@code AccountAdminService.ban(...)} so feature {@code 100-admin-moderation}
 * can archive {@code PUBLISHED} recipes and reject {@code PENDING} submissions in the same transaction
 * ({@code UC-100-03} AF 3.1, Edge Case 5).
 */
public record AccountBannedEvent(long userId, long actorId, String reason) {
}
