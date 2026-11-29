package com.wikicook.admin.domain;

/** Polymorphic report target categories backed by mutually exclusive foreign keys on {@code reports} (V501/V503). */
public enum ReportTargetType {
    RECIPE,
    REVIEW,
    COOKSNAP,
    USER
}
