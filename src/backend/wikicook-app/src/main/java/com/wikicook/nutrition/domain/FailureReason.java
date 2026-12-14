package com.wikicook.nutrition.domain;

/** Why an estimate failed or was dropped: {@code recipe_nutrition.last_error} and {@code ai_requests.reason} (R7). */
public enum FailureReason {
    AI_ERROR,
    TIMEOUT,
    MALFORMED,
    NEGATIVE,
    OUT_OF_RANGE,
    MACRO_MISMATCH,
    USAGE_CAP,
    NOTHING_TO_ESTIMATE,
    NO_SERVINGS,
    INTERRUPTED,
    QUEUE_FULL,
    /** The recipe changed while the AI was working: the result was dropped (research R5). */
    STALE
}
