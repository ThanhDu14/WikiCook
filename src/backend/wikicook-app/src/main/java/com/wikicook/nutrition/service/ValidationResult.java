package com.wikicook.nutrition.service;

import com.wikicook.nutrition.domain.DietLabel;
import com.wikicook.nutrition.domain.FailureReason;
import java.util.List;

/** Verdict of {@link NutritionValidator} on one LLM reply (research R8). */
public sealed interface ValidationResult {

    /**
     * Per-serving values, rounded to whole numbers (FR-015).
     *
     * @param droppedLabels labels the AI sent but that are unknown or contradict the catalogue; for logs only, never
     *                      shown (they may hold any text, HTML included)
     */
    record Accepted(int kcal, int proteinG, int carbsG, int fatG, List<DietLabel> labels, List<String> droppedLabels)
            implements ValidationResult {

        public Accepted {
            labels = List.copyOf(labels);
            droppedLabels = List.copyOf(droppedLabels);
        }
    }

    /** The reply must not be stored; {@code reason} is the first rule that failed. */
    record Rejected(FailureReason reason) implements ValidationResult {
    }
}
