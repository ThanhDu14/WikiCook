package com.wikicook.nutrition.domain;

import java.util.List;

/**
 * A validated estimate, per serving and rounded (FR-015), ready to be stored.
 *
 * @param excludedJson {@code {"toTaste": [...], "optional": [...]}}, names at the time of the estimate
 */
public record EstimateValues(int kcal, int proteinG, int carbsG, int fatG, List<DietLabel> dietLabels,
                             boolean lowConfidence, String excludedJson) {

    public EstimateValues {
        dietLabels = List.copyOf(dietLabels);
    }
}
