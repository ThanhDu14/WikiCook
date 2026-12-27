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
import com.wikicook.ai.quota.AiFeature;
import com.wikicook.ai.quota.AiOutcome;
import com.wikicook.ai.quota.AiQuotaService;
import com.wikicook.ai.quota.AiTrigger;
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
 * An operator starts it on purpose ({@link NutritionPrecomputeRunner}); it is not held back by the app's daily cap,
 * but each call is written to {@code ai_requests} and counts towards it.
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
    private final LlmPacer pacer;
    private final Duration timeout;
    private final TransactionTemplate transaction;
    private final Clock clock;
    private final ObjectMapper json;
    private final Sleeper sleeper;

    @Autowired
    public NutritionPrecompute(JdbcTemplate jdbc, EstimationInputBuilder inputs, NutritionPromptBuilder prompts,
                               LlmClient llm, NutritionValidator validator, EstimationService estimations,
                               RecipeNutritionRepository rows, AiQuotaService quota, LlmPacer pacer, AiProperties ai,
                               TransactionTemplate transaction, Clock clock, ObjectMapper json) {
        this(jdbc, inputs, prompts, llm, validator, estimations, rows, quota, pacer, ai, transaction, clock, json,
                Sleeper.THREAD);
    }

    NutritionPrecompute(JdbcTemplate jdbc, EstimationInputBuilder inputs, NutritionPromptBuilder prompts,
                        LlmClient llm, NutritionValidator validator, EstimationService estimations,
                        RecipeNutritionRepository rows, AiQuotaService quota, LlmPacer pacer, AiProperties ai,
                        TransactionTemplate transaction, Clock clock, ObjectMapper json, Sleeper sleeper) {
        this.jdbc = jdbc;
        this.inputs = inputs;
        this.prompts = prompts;
        this.llm = llm;
        this.validator = validator;
        this.estimations = estimations;
        this.rows = rows;
        this.quota = quota;
        this.pacer = pacer;
        this.timeout = ai.llm().timeout();
        this.transaction = transaction;
        this.clock = clock;
        this.json = json;
        this.sleeper = sleeper;
    }

    /** Newest first, the order of the search page. Estimates the AI got wrong are left to an administrator. */
    List<Long> pending(int limit) {
        return jdbc.queryForList("""
                SELECT r.id FROM recipes r LEFT JOIN recipe_nutrition n ON n.recipe_id = r.id
                 WHERE r.status = 'PUBLISHED'
                   AND (n.recipe_id IS NULL OR (n.status = 'FAILED' AND n.last_error IN
                        ('AI_ERROR', 'TIMEOUT', 'INTERRUPTED', 'USAGE_CAP', 'QUEUE_FULL')))
                 ORDER BY r.published_at DESC, r.id DESC
                 LIMIT ?
                """, Long.class, limit);
    }

    public Summary run(int limit, int batchSize) throws InterruptedException {
        return run(pending(limit), batchSize);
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
        for (int from = 0; from < items.size(); from += batchSize) {
            List<Item> batch = items.subList(from, Math.min(from + batchSize, items.size()));
            Map<Integer, JsonNode> replies;
            calls++;
            try {
                replies = byNumber(send(prompts.buildBatch(batch.stream().map(Item::input).toList())));
            } catch (AiRateLimitedException e) {
                record(batch.getFirst().recipeId(), AiOutcome.FAILED, true, FailureReason.AI_ERROR);
                log.warn("Nutrition precompute: the quota of the key is used up; run it again later");
                return new Summary(stored, rejected, calls, true);
            } catch (AiUnavailableException e) {
                record(batch.getFirst().recipeId(), AiOutcome.FAILED, true, FailureReason.AI_ERROR);
                log.warn("Nutrition precompute: a batch of {} failed: {}", batch.size(), e.getMessage());
                if (++failedInARow == MAX_FAILED_BATCHES) {
                    return new Summary(stored, rejected, calls, true);
                }
                continue;
            }
            failedInARow = 0;
            for (int i = 0; i < batch.size(); i++) {
                JsonNode reply = total(replies.get(i + 1), batch.get(i).input().included().size());
                Boolean ok = store(batch.get(i), reply, i == 0);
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
    private Boolean store(Item item, JsonNode reply, boolean firstOfCall) {
        long id = item.recipeId();
        String fingerprint = item.input().fingerprint();
        boolean unchanged = inputs.build(id).filter(now -> now.fingerprint().equals(fingerprint)).isPresent();
        if (reply == null || !unchanged) {
            if (firstOfCall) {
                record(id, AiOutcome.FAILED, true, unchanged ? FailureReason.MALFORMED : FailureReason.STALE);
            }
            return null;
        }
        ValidationResult result = validator.validate(reply.toString(), item.input().servings(), item.input().facts());
        return transaction.execute(status -> {
            rows.upsertCalculating(id, fingerprint);
            if (result instanceof Rejected rejected) {
                rows.markFailedIfFingerprint(id, fingerprint, rejected.reason());
                record(id, AiOutcome.REJECTED, firstOfCall, rejected.reason());
                return false;
            }
            rows.writeResultIfFingerprint(id, fingerprint, estimations.values(item.input(), (Accepted) result),
                    clock.instant());
            record(id, AiOutcome.SUCCESS, firstOfCall, null);
            return true;
        });
    }

    /** One attempt per recipe for the administrator's history; only the first of a call counts as an LLM call. */
    private void record(long recipeId, AiOutcome outcome, boolean calledLlm, FailureReason reason) {
        long row = quota.reserveForRecipe(AiFeature.NUTRITION, AiTrigger.IMPORT, recipeId, null).requestRowId();
        quota.finish(row, outcome, calledLlm, null, reason == null ? null : reason.name());
    }

    private String send(LlmRequest request) throws InterruptedException {
        for (int sends = 1; ; sends++) {
            pacer.awaitTurn();
            try {
                return llm.complete(request, timeout, CancellationToken.none()).text();
            } catch (AiOverloadedException e) {
                if (sends >= MAX_SENDS) {
                    throw e;
                }
                sleeper.sleep(Duration.ofSeconds(5L * sends));
            } catch (AiRateLimitedException e) {
                if (sends >= 2) {
                    throw e;
                }
                sleeper.sleep(QUOTA_WAIT);
            }
        }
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
