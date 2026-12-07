package com.wikicook.admin.domain;

/** Moderator resolution actions available when handling open community reports (AD06-ReportDetail, FR-009). */
public enum ReportResolutionType {
    HIDE_CONTENT,
    DELETE_CONTENT,
    WARN_USER,
    SUSPEND_USER,
    DISMISS
}
