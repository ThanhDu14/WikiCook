package com.wikicook.admin.domain;

/** Disciplinary moderation action codes stored in {@code moderation_actions.action} (V503__admin.sql). */
public enum ModerationActionType {
    HIDE,
    UNHIDE,
    DELETE,
    WARN
}
