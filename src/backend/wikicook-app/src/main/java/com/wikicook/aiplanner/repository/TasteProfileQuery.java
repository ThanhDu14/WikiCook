package com.wikicook.aiplanner.repository;

import java.util.Optional;

/**
 * The user's taste vector (research R15): the L2-normalised mean of the vectors of the recipes they saved or rated
 * ≥ 4★ lately. Computed when needed, never stored. Empty when there is nothing to learn from; ranking then falls back
 * to the smoothed rating.
 */
public interface TasteProfileQuery {

    Optional<float[]> tasteVector(long userId);
}
