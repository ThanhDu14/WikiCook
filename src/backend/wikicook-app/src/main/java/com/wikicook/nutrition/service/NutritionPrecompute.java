package com.wikicook.nutrition.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.wikicook.ai.AiOverloadedException;
import com.wikicook.ai.AiRateLimitedException;
import com.wikicook.ai.AiUnavailableException;
import com.wikicook.ai.config.AiProperties;
import com.wikicook.ai.llm.CancellationToken;
import com.wikicook.ai.llm.LlmClient;
import com.wikicook.ai.llm.LlmRequest;
import com.wikicook.ai.quota.AiOutcome;
import com.wikicook.ai.quota.AiQuotaService;
import com.wikicook.ai.quota.Reservation;
import com.wikicook.nutrition.config.NutritionProperties;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.nutrition.service.ValidationResult.Accepted;
import com.wikicook.nutrition.service.ValidationResult.Rejected;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Fills in the estimates of published recipes that have none (research R3), many recipes per LLM call so that a large
 * catalogue fits in the quota of one key. Every reply passes the same validator as a normal estimate. A provider
 * failure stores nothing, so the next run picks those recipes up again; a used-up quota ends the run.
 * An operator starts it on purpose ({@link NutritionPrecomputeRunner}); each send must first reserve a place in
 * the same daily nutrition quota used by the worker (FR-020).
 */
@Service
public class NutritionPrecompute {

    private static final Logger log = LoggerFactory.getLogger(NutritionPrecompute.class);

    static final int MAX_SENDS = 5;
    static final Duration QUOTA_WAIT = Duration.ofSeconds(65); // a per-minute quota is free again after this
    static final int MAX_FAILED_BATCHES = 3;

    public record Summary(int stored, int rejected, int calls, boolean stoppedEarly) {
    }

    private record Item(long recipeId, EstimationInput input) {
    }

    private final JdbcTemplate jdbc;
    private final EstimationInputBuilder inputs;
    private final NutritionPromptBuilder prompts;
    private final LlmClient llm;
    private final NutritionValidator validator;
    private final EstimationService estimations;
    private final RecipeNutritionRepository rows;
    private final AiQuotaService quota;
    private final Duration minInterval;
    private final Duration timeout;
    private final TransactionTemplate transaction;
    private final Clock clock;
    private final ObjectMapper json;
    private final Sleeper sleeper;

    @Autowired
    public NutritionPrecompute(JdbcTemplate jdbc, EstimationInputBuilder inputs, NutritionPromptBuilder prompts,
                               LlmClient llm, NutritionValidator validator, EstimationService estimations,
                               RecipeNutritionRepository rows, AiQuotaService quota, NutritionProperties nutrition,
                               AiProperties ai,
                               TransactionTemplate transaction, Clock clock, ObjectMapper json) {
        this(jdbc, inputs, prompts, llm, validator, estimations, rows, quota, nutrition.minInterval(), ai,
                transaction, clock, json, Sleeper.THREAD);
    }

    NutritionPrecompute(JdbcTemplate jdbc, EstimationInputBuilder inputs, NutritionPromptBuilder prompts,
                        LlmClient llm, NutritionValidator validator, EstimationService estimations,
                        RecipeNutritionRepository rows, AiQuotaService quota, Duration minInterval, AiProperties ai,
                        TransactionTemplate transaction, Clock clock, ObjectMapper json, Sleeper sleeper) {
        this.jdbc = jdbc;
        this.inputs = inputs;
        this.prompts = prompts;
        this.llm = llm;
        this.validator = validator;
        this.estimations = estimations;
        this.rows = rows;
        this.quota = quota;
        this.minInterval = minInterval;
        this.timeout = ai.llm().timeout();
        this.transaction = transaction;
        this.clock = clock;
        this.json = json;
        this.sleeper = sleeper;
    }

    /** Newest first, the order of the search page. Estimates the AI got wrong are left to an administrator. */
    List<Long> pending(int limit) {
        return pending(limit, 0, 1);
    }

    /** Only the recipes of one part out of {@code shards}, so that runs side by side never ask for the same recipe. */
    List<Long> pending(int limit, int shard, int shards) {
        return jdbc.queryForList("""
                SELECT r.id FROM recipes r LEFT JOIN recipe_nutrition n ON n.recipe_id = r.id
                 WHERE r.status = 'PUBLISHED'
                   AND (n.recipe_id IS NULL OR (n.status = 'FAILED' AND n.last_error IN
                        ('AI_ERROR', 'TIMEOUT', 'INTERRUPTED', 'USAGE_CAP', 'QUEUE_FULL')))
                   AND mod(r.id, ?) = ?
                 ORDER BY r.published_at DESC, r.id DESC
                 LIMIT ?
                """, Long.class, shards, shard, limit);
    }

    public Summary run(int limit, int batchSize, int shard, int shards) throws InterruptedException {
        return run(pending(limit, shard, shards), batchSize);
    }

    Summary run(List<Long> recipeIds, int batchSize) throws InterruptedException {
        List<Item> items = new ArrayList<>();
        for (long id : recipeIds) {
            inputs.build(id).filter(input -> input.servings() != null).ifPresent(input -> {
                if (input.included().isEmpty()) {
                    transaction.executeWithoutResult(status -> {
                        rows.upsertCalculating(id, input.fingerprint());
                        rows.markFailedIfFingerprint(id, input.fingerprint(), FailureReason.NOTHING_TO_ESTIMATE);
                    });
                } else {
                    items.add(new Item(id, input));
                }
            });
        }
        int stored = 0;
        int rejected = 0;
        int calls = 0;
        int failedInARow = 0;
        batches:
        for (int from = 0; from < items.size(); from += batchSize) {
            List<Item> batch = items.subList(from, Math.min(from + batchSize, items.size()));
            LlmRequest request = prompts.buildBatch(batch.stream().map(Item::input).toList());
            Map<Integer, JsonNode> replies;
            Reservation reservation;
            for (int sends = 1; ; sends++) {
                reservation = awaitReservation(batch.getFirst().recipeId());
                if (!reservation.llmAllowed()) {
                    markCapped(items.subList(from, items.size()), reservation);
                    log.warn("Nutrition precompute: daily nutrition cap reached; no further calls");
                    return new Summary(stored, rejected, calls, true);
                }
                calls++;
                try {
                    replies = byNumber(llm.complete(request, timeout, CancellationToken.none()).text());
                    break;
                } catch (AiUnavailableException e) {
                    quota.finish(reservation.requestRowId(), AiOutcome.FAILED, true, null, FailureReason.AI_ERROR.name());
                    if (e instanceof AiOverloadedException && sends < MAX_SENDS) {
                        sleeper.sleep(Duration.ofSeconds(5L * sends));
                        continue;
                    }
                    if (e instanceof AiRateLimitedException && sends == 1) {
                        sleeper.sleep(QUOTA_WAIT);
                        continue;
                    }
                    log.warn("Nutrition precompute: a batch of {} failed: {}", batch.size(), e.getMessage());
                    if (e instanceof AiRateLimitedException || ++failedInARow == MAX_FAILED_BATCHES) {
                        return new Summary(stored, rejected, calls, true);
                    }
                    continue batches;
                }
            }
            failedInARow = 0;
            for (int i = 0; i < batch.size(); i++) {
                JsonNode reply = total(replies.get(i + 1), batch.get(i).input().included().size());
                Boolean ok = store(batch.get(i), reply, i == 0 ? reservation : null);
                if (ok != null) {
                    stored += ok ? 1 : 0;
                    rejected += ok ? 0 : 1;
                }
            }
            log.info("Nutrition precompute: {} of {} recipes done, {} stored, {} rejected, {} calls",
                    Math.min(from + batchSize, items.size()), items.size(), stored, rejected, calls);
        }
        return new Summary(stored, rejected, calls, false);
    }

    /** Each send, including a retry, competes for the same slot. Never hold a database lock during sleep. */
    private Reservation awaitReservation(long recipeId) throws InterruptedException {
        while (true) {
            var slot = quota.tryReserveNutritionImport(recipeId, minInterval);
            if (slot.reservation() != null) {
                return slot.reservation();
            }
            sleeper.sleep(slot.retryAfter());
        }
    }

    /**
     * Adds the ingredients up into the totals the validator checks.
     *
     * @return null when the recipe or one of its ingredients is missing; a figure that is not a number stays out, so
     *         the validator calls the reply malformed
     */
    private JsonNode total(JsonNode reply, int ingredients) {
        if (reply == null || reply.path("items").size() != ingredients) {
            return null;
        }
        ObjectNode total = json.createObjectNode();
        for (String field : List.of("kcal", "protein_g", "carbs_g", "fat_g")) {
            double sum = 0;
            boolean numbers = true;
            for (JsonNode item : reply.path("items")) {
                // a negative part must not hide in the sum
                numbers &= item.path(field).isNumber() && item.path(field).asDouble() >= 0;
                sum += item.path(field).asDouble();
            }
            if (numbers) {
                total.put(field, sum);
            }
        }
        total.set("diet_labels", reply.path("diet_labels"));
        return total;
    }

    /** @return null when the reply left the recipe out or the recipe changed meanwhile: nothing is stored */
    private Boolean store(Item item, JsonNode reply, Reservation reservation) {
        long id = item.recipeId();
        String fingerprint = item.input().fingerprint();
        boolean unchanged = inputs.build(id).filter(now -> now.fingerprint().equals(fingerprint)).isPresent();
        if (reply == null || !unchanged) {
            if (reservation != null) {
                record(id, reservation, AiOutcome.FAILED, unchanged ? FailureReason.MALFORMED : FailureReason.STALE);
            }
            return null;
        }
        ValidationResult result = validator.validate(reply.toString(), item.input().servings(), item.input().facts());
        return transaction.execute(status -> {
            rows.upsertCalculating(id, fingerprint);
            if (result instanceof Rejected rejected) {
                rows.markFailedIfFingerprint(id, fingerprint, rejected.reason());
                record(id, reservation, AiOutcome.REJECTED, rejected.reason());
                return false;
            }
            rows.writeResultIfFingerprint(id, fingerprint, estimations.values(item.input(), (Accepted) result),
                    clock.instant());
            record(id, reservation, AiOutcome.SUCCESS, null);
            return true;
        });
    }

    /** The first recipe owns the reservation. The others share its call and need only a history row. */
    private void record(long id, Reservation reservation, AiOutcome outcome, FailureReason reason) {
        String detail = reason == null ? null : reason.name();
        if (reservation == null) {
            quota.recordNutritionImport(id, outcome, detail);
        } else {
            quota.finish(reservation.requestRowId(), outcome, true, null, detail);
        }
    }

    /** N18: mark the unsent remainder without overwriting a result produced since the run started. */
    private void markCapped(List<Item> remaining, Reservation denied) {
        transaction.executeWithoutResult(status -> {
            quota.finish(denied.requestRowId(), AiOutcome.QUOTA_CAP, false, null, FailureReason.USAGE_CAP.name());
            for (Item item : remaining) {
                int updated = jdbc.update("""
                        INSERT INTO recipe_nutrition (recipe_id, status, input_fingerprint, last_error)
                        VALUES (?, 'FAILED', ?, 'USAGE_CAP')
                        ON CONFLICT (recipe_id) DO UPDATE SET last_error = 'USAGE_CAP', updated_at = now()
                         WHERE recipe_nutrition.status = 'FAILED'
                           AND recipe_nutrition.input_fingerprint = EXCLUDED.input_fingerprint
                           AND recipe_nutrition.last_error IN ('AI_ERROR', 'TIMEOUT', 'INTERRUPTED', 'USAGE_CAP', 'QUEUE_FULL')
                        """, item.recipeId(), item.input().fingerprint());
                if (updated == 1 && item.recipeId() != remaining.getFirst().recipeId()) {
                    quota.recordNutritionImport(item.recipeId(), AiOutcome.QUOTA_CAP, FailureReason.USAGE_CAP.name());
                }
            }
        });
    }

    private Map<Integer, JsonNode> byNumber(String reply) {
        Map<Integer, JsonNode> found = new HashMap<>();
        try {
            for (JsonNode node : json.readTree(reply)) {
                found.putIfAbsent(node.path("n").asInt(), node);
            }
        } catch (JsonProcessingException e) {
            throw new AiUnavailableException("The reply is not JSON");
        }
        return found;
    }
}
