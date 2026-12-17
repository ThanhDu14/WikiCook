package com.wikicook.nutrition.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.ai.config.AiProperties;
import com.wikicook.ai.llm.CancellationToken;
import com.wikicook.ai.llm.LlmClient;
import com.wikicook.ai.quota.AiFeature;
import com.wikicook.ai.quota.AiOutcome;
import com.wikicook.ai.quota.AiQuotaService;
import com.wikicook.ai.quota.AiTrigger;
import com.wikicook.ai.quota.Reservation;
import com.wikicook.nutrition.domain.EstimateValues;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.nutrition.service.ValidationResult.Accepted;
import com.wikicook.nutrition.service.ValidationResult.Rejected;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Makes one estimate (research R7–R9): reads the input, logs the attempt in {@code ai_requests}, calls the LLM at
 * most once, validates the reply and stores it. A failure is recorded and never retried (FR-006); only an
 * administrator's "Recalculate" calls the AI again. Every write is guarded by the task's fingerprint, so a result for
 * an older version of the recipe changes nothing ({@code STALE}, research R5). Runs on the worker thread only.
 */
@Service
public class EstimationService {

    private static final Logger log = LoggerFactory.getLogger(EstimationService.class);

    private final EstimationInputBuilder inputs;
    private final NutritionPromptBuilder prompts;
    private final LlmClient llm;
    private final NutritionValidator validator;
    private final AiQuotaService quota;
    private final RecipeNutritionRepository rows;
    private final LlmPacer pacer;
    private final Duration timeout;
    private final Clock clock;
    private final ObjectMapper json;

    public EstimationService(EstimationInputBuilder inputs, NutritionPromptBuilder prompts, LlmClient llm,
                             NutritionValidator validator, AiQuotaService quota, RecipeNutritionRepository rows,
                             LlmPacer pacer, AiProperties ai, Clock clock, ObjectMapper json) {
        this.inputs = inputs;
        this.prompts = prompts;
        this.llm = llm;
        this.validator = validator;
        this.quota = quota;
        this.rows = rows;
        this.pacer = pacer;
        this.timeout = ai.llm().timeout();
        this.clock = clock;
        this.json = json;
    }

    public void process(NutritionTask task) {
        Optional<EstimationInput> found = inputs.build(task.recipeId());
        if (found.isEmpty()) {
            return; // the recipe was deleted, and its row with it
        }
        EstimationInput input = found.get();
        if (!input.fingerprint().equals(task.fingerprint())) {
            // edited after the task was queued: a newer task, if any, has reset the row and this write changes nothing
            rows.markFailedIfFingerprint(task.recipeId(), task.fingerprint(), FailureReason.STALE);
            return;
        }
        Reservation reservation = quota.reserveForRecipe(AiFeature.NUTRITION, task.trigger(), task.recipeId(),
                task.actorId());
        if (input.servings() == null) {
            fail(task, reservation, AiOutcome.FAILED, false, FailureReason.NO_SERVINGS);
            return;
        }
        if (input.included().isEmpty()) {
            fail(task, reservation, AiOutcome.FAILED, false, FailureReason.NOTHING_TO_ESTIMATE);
            return;
        }
        if (!reservation.llmAllowed()) {
            fail(task, reservation, AiOutcome.QUOTA_CAP, false, FailureReason.USAGE_CAP);
            return;
        }
        String reply;
        Instant start = clock.instant();
        try {
            pacer.awaitTurn();
            start = clock.instant();
            reply = llm.complete(prompts.build(input), timeout, CancellationToken.none()).text();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            fail(task, reservation, AiOutcome.FAILED, false, FailureReason.INTERRUPTED);
            return;
        } catch (RuntimeException e) {
            boolean timedOut = Duration.between(start, clock.instant()).compareTo(timeout) >= 0;
            // the message names the HTTP status or the I/O problem; the key travels in a header and is never in it
            log.warn("Nutrition estimate of recipe {} failed ({}): {}: {}", task.recipeId(),
                    timedOut ? "TIMEOUT" : "AI_ERROR", e.getClass().getSimpleName(), e.getMessage());
            fail(task, reservation, timedOut ? AiOutcome.TIMEOUT : AiOutcome.FAILED, true,
                    timedOut ? FailureReason.TIMEOUT : FailureReason.AI_ERROR);
            return;
        }
        ValidationResult result = validator.validate(reply, input.servings(), input.facts());
        if (result instanceof Rejected rejected) {
            fail(task, reservation, AiOutcome.REJECTED, true, rejected.reason());
            return;
        }
        Accepted accepted = (Accepted) result;
        EstimateValues values = new EstimateValues(accepted.kcal(), accepted.proteinG(), accepted.carbsG(),
                accepted.fatG(), accepted.labels(), !input.toTaste().isEmpty(), excludedJson(input));
        int stored = rows.writeResultIfFingerprint(task.recipeId(), task.fingerprint(), values, clock.instant());
        quota.finish(reservation.requestRowId(), AiOutcome.SUCCESS, true, null,
                stored == 0 ? FailureReason.STALE.name() : null);
        if (!accepted.droppedLabels().isEmpty()) {
            log.debug("Nutrition estimate of recipe {}: {} AI labels dropped", task.recipeId(),
                    accepted.droppedLabels().size());
        }
    }

    private void fail(NutritionTask task, Reservation reservation, AiOutcome outcome, boolean calledLlm,
                      FailureReason reason) {
        if (task.trigger() == AiTrigger.ADMIN_RECALC) {
            // research R10: a failed recalculation keeps the figures on show; the attempt still says why
            rows.markFailedUnlessAvailable(task.recipeId(), task.fingerprint(), reason);
            quota.finish(reservation.requestRowId(), outcome, calledLlm, null, reason.name());
            return;
        }
        int stored = rows.markFailedIfFingerprint(task.recipeId(), task.fingerprint(), reason);
        quota.finish(reservation.requestRowId(), outcome, calledLlm, null,
                stored == 0 ? FailureReason.STALE.name() : reason.name());
    }

    /** {@code {"toTaste": [...], "optional": [...]}} with the names at the time of the estimate (FR-012, FR-013). */
    private String excludedJson(EstimationInput input) {
        Map<String, List<String>> excluded = new LinkedHashMap<>();
        excluded.put("toTaste", input.toTaste());
        excluded.put("optional", input.optional());
        try {
            return json.writeValueAsString(excluded);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot write the excluded ingredients", e);
        }
    }
}
