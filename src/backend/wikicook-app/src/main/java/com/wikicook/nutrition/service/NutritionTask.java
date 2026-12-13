package com.wikicook.nutrition.service;

import com.wikicook.ai.quota.AiTrigger;
import java.time.Instant;

/**
 * One estimate waiting in {@link NutritionQueue} (data-model.md section 5).
 *
 * @param fingerprint the input the estimate is for; its result is stored only while the row still has it (R5)
 * @param actorId     the administrator of an {@code ADMIN_RECALC}, otherwise {@code null}
 */
public record NutritionTask(long recipeId, String fingerprint, AiTrigger trigger, Long actorId, Instant enqueuedAt) {

    /** Lower goes first: a seed import of 1,000 recipes never delays a normal approval (NFR-001). */
    int priority() {
        return trigger == AiTrigger.IMPORT ? 1 : 0;
    }
}
