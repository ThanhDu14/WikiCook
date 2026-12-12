package com.wikicook.nutrition.service;

import com.wikicook.ai.quota.AiTrigger;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.domain.RecipeNutrition;
import com.wikicook.nutrition.dto.AdminEstimatePageDto;
import com.wikicook.nutrition.dto.AdminEstimateRowDto;
import com.wikicook.nutrition.dto.AttemptDto;
import com.wikicook.nutrition.repository.AdminEstimateQuery;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.nutrition.service.exception.AlreadyQueuedException;
import com.wikicook.nutrition.service.exception.NoEstimateException;
import com.wikicook.nutrition.service.exception.RecipeNotFoundException;
import com.wikicook.nutrition.service.exception.RecipeNotPublishedException;
import java.time.Clock;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The administrator's tools (US7, FR-023 – FR-027): the list, the attempts, "Recalculate" (the only way to ask the AI
 * again, FR-006) and hide/unhide. Every change writes its audit row in the same transaction (US7-6).
 */
@Service
public class NutritionAdminService {

    static final int MAX_REASON = 300;

    private final AdminEstimateQuery query;
    private final EstimationInputBuilder inputs;
    private final RecipeNutritionRepository rows;
    private final NutritionQueue queue;
    private final NutritionAudit audit;
    private final Clock clock;

    public NutritionAdminService(AdminEstimateQuery query, EstimationInputBuilder inputs,
                                 RecipeNutritionRepository rows, NutritionQueue queue, NutritionAudit audit,
                                 Clock clock) {
        this.query = query;
        this.inputs = inputs;
        this.rows = rows;
        this.queue = queue;
        this.audit = audit;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public AdminEstimatePageDto list(String status, String q, int page, int size) {
        AdminEstimateQuery.Page found = query.list(status, q, page, size);
        List<AdminEstimateRowDto> items = found.rows().stream().map(row -> new AdminEstimateRowDto(
                row.recipeId(), row.title(), row.status(), row.kcal(), row.lastAttemptAt(), row.lastOutcome(),
                row.lastReason(), row.hiddenReason(), queue.isQueued(row.recipeId()))).toList();
        return new AdminEstimatePageDto(items, page, size, found.total());
    }

    @Transactional(readOnly = true)
    public List<AttemptDto> attempts(long recipeId) {
        query.recipeStatus(recipeId).orElseThrow(RecipeNotFoundException::new);
        return query.attempts(recipeId);
    }

    /**
     * Queues one {@code ADMIN_RECALC} and returns at once. Figures on show stay until a valid result replaces them
     * (US7-2); only a recipe without an estimate for its current input gets a {@code CALCULATING} row.
     */
    @Transactional
    public void recalculate(long recipeId, long actorId) {
        String status = query.recipeStatus(recipeId).orElseThrow(RecipeNotFoundException::new);
        if (!"PUBLISHED".equals(status)) {
            throw new RecipeNotPublishedException();
        }
        String fingerprint = inputs.build(recipeId).orElseThrow(RecipeNotFoundException::new).fingerprint();
        if (queue.contains(recipeId, fingerprint)) {
            throw new AlreadyQueuedException();
        }
        Optional<RecipeNutrition> row = rows.findById(recipeId);
        if (row.map(RecipeNutrition::inputFingerprint).filter(fingerprint::equals).isEmpty()) {
            rows.upsertCalculating(recipeId, fingerprint);
        }
        if (!queue.offer(new NutritionTask(recipeId, fingerprint, AiTrigger.ADMIN_RECALC, actorId, clock.instant()))) {
            rows.markFailedUnlessAvailable(recipeId, fingerprint, FailureReason.QUEUE_FULL);
        }
        audit.recalcRequested(actorId, recipeId);
    }

    /** Idempotent: hiding again keeps the estimate hidden with the new reason (FR-025). */
    @Transactional
    public void hide(long recipeId, long actorId, String reason) {
        String trimmed = reason == null ? "" : reason.strip();
        if (trimmed.isEmpty() || trimmed.length() > MAX_REASON) {
            throw new IllegalArgumentException("A hide reason of 1 to 300 characters is required");
        }
        if (rows.hide(recipeId, trimmed, actorId) == 0) {
            throw new NoEstimateException();
        }
        audit.hidden(actorId, recipeId, trimmed);
    }

    @Transactional
    public void unhide(long recipeId, long actorId) {
        if (rows.unhide(recipeId) == 0) {
            throw new NoEstimateException();
        }
        audit.unhidden(actorId, recipeId);
    }
}
