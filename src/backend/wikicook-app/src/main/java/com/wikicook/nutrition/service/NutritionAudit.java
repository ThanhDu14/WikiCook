package com.wikicook.nutrition.service;

import com.wikicook.auth.api.AuditWriter;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * The audit trail of the administrator's nutrition actions (FR-026, research R11), written through the
 * {@link AuditWriter} of 010 in the caller's transaction: no action without its entry. {@code details} only holds
 * the reason, never a name or an email (010 NFR-009).
 */
@Component
public class NutritionAudit {

    public static final String RECALC_REQUESTED = "NUTRITION_RECALC_REQUESTED";
    public static final String HIDDEN = "NUTRITION_HIDDEN";
    public static final String UNHIDDEN = "NUTRITION_UNHIDDEN";
    static final String TARGET_TYPE = "RECIPE";

    private final AuditWriter writer;

    public NutritionAudit(AuditWriter writer) {
        this.writer = writer;
    }

    public void recalcRequested(long actorId, long recipeId) {
        writer.write(RECALC_REQUESTED, actorId, TARGET_TYPE, recipeId, Map.of());
    }

    public void hidden(long actorId, long recipeId, String reason) {
        writer.write(HIDDEN, actorId, TARGET_TYPE, recipeId, Map.of("reason", reason));
    }

    public void unhidden(long actorId, long recipeId) {
        writer.write(UNHIDDEN, actorId, TARGET_TYPE, recipeId, Map.of());
    }
}
