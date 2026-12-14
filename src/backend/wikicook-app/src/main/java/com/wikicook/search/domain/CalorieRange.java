package com.wikicook.search.domain;

/**
 * Calorie bands of the search filter (090 US6-1, contracts/integration.md 3.2: &lt; 300 / 300–500 / 500–800 /
 * &gt; 800 kcal per serving). Bounds are whole kcal and both included, so 500 is in {@link #FROM_300_TO_500} only.
 * One at a time; recipes without a shown estimate are left out while a band is picked (US6-2).
 */
public enum CalorieRange {
    UNDER_300(null, 299),
    FROM_300_TO_500(300, 500),
    FROM_500_TO_800(501, 800),
    OVER_800(801, null);

    private final Integer minKcal;
    private final Integer maxKcal;

    CalorieRange(Integer minKcal, Integer maxKcal) {
        this.minKcal = minKcal;
        this.maxKcal = maxKcal;
    }

    /** Lower bound, or {@code null} when open. */
    public Integer minKcal() {
        return minKcal;
    }

    /** Upper bound, or {@code null} when open. */
    public Integer maxKcal() {
        return maxKcal;
    }
}
