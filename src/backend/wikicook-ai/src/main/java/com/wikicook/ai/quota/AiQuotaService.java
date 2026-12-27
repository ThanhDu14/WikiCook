package com.wikicook.ai.quota;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.ai.config.AiProperties;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiFunction;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Limits counted on {@code ai_requests} (research R11): a daily cap per feature shared by 031 and 090, and
 * {@value #HOURLY_LIMIT} counted meal planner generations per user in a rolling hour.
 */
public class AiQuotaService {

    public static final int HOURLY_LIMIT = 5;
    static final Duration WINDOW = Duration.ofMinutes(60);
    static final ZoneId VIETNAM = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final int REASON_LENGTH = 100;

    private final AiRequestRepository repository;
    private final TransactionTemplate transaction;
    private final AiProperties.DailyCap dailyCap;
    private final Clock clock;
    private final ObjectMapper json = new ObjectMapper().findAndRegisterModules();

    public AiQuotaService(AiRequestRepository repository, TransactionTemplate transaction,
                          AiProperties.DailyCap dailyCap, Clock clock) {
        this.repository = repository;
        this.transaction = transaction;
        this.dailyCap = dailyCap;
        this.clock = clock;
    }

    /**
     * Writes the {@code ai_requests} row (outcome {@code FAILED} until {@link #finish}) and decides whether the
     * feature still has room in today's cap. The advisory lock makes check and insert atomic across instances.
     */
    public Reservation reserve(AiFeature feature, AiTrigger trigger, Long userId, Long recipeId,
                               LocalDate weekStart, Integer requestedSlots, Object constraints) {
        return reserve(feature, trigger, userId, recipeId, weekStart, requestedSlots, constraints, null);
    }

    /** As above, keeping the client's {@code requestId} so {@link #constraintsOf} finds the row later (031 FR-040). */
    public Reservation reserve(AiFeature feature, AiTrigger trigger, Long userId, Long recipeId,
                               LocalDate weekStart, Integer requestedSlots, Object constraints, UUID requestId) {
        String constraintsJson = toJson(constraints);
        return reserveRow(feature, (allowed, now) -> new AiRequest(null, feature, userId, recipeId, null, trigger,
                AiOutcome.FAILED, allowed, false, weekStart, requestedSlots, null, constraintsJson, null, now),
                requestId);
    }

    /**
     * {@link #reserve} for a call about one recipe (spec 090): no user, no week. {@code actorId} is the administrator
     * who asked for an {@code ADMIN_RECALC} (FR-026), {@code null} for the automatic triggers.
     */
    public Reservation reserveForRecipe(AiFeature feature, AiTrigger trigger, long recipeId, Long actorId) {
        return reserveRow(feature, (allowed, now) -> new AiRequest(null, feature, null, recipeId, actorId, trigger,
                AiOutcome.FAILED, allowed, false, null, null, null, null, null, now), null);
    }

    /** A positive delay means no reservation was made. Retry after sleeping outside the transaction. */
    public record ImportSlot(Duration retryAfter, Reservation reservation) {
    }

    /** The feature lock covers both checks and the insert, even when the import runs in several JVMs. */
    public ImportSlot tryReserveNutritionImport(long recipeId, Duration minInterval) {
        return transaction.execute(status -> {
            AiFeature feature = AiFeature.NUTRITION;
            repository.lockFeature(feature);
            Instant now = clock.instant();
            boolean allowed = repository.countCalledLlmSince(feature, startOfDay(now)) < cap(feature);
            if (allowed && minInterval.isPositive()) {
                Duration delay = repository.lastCall(feature)
                        .map(last -> Duration.between(now, last.plus(minInterval))).orElse(Duration.ZERO);
                if (delay.isPositive()) {
                    return new ImportSlot(delay, null);
                }
            }
            long id = repository.insert(new AiRequest(null, feature, null, recipeId, null, AiTrigger.IMPORT,
                    AiOutcome.FAILED, allowed, false, null, null, null, null, null, now));
            return new ImportSlot(Duration.ZERO, new Reservation(id, allowed));
        });
    }

    /** History for an import that shares a batch call or was refused. Never reserves a provider call. */
    public void recordNutritionImport(long recipeId, AiOutcome outcome, String reason) {
        repository.insert(new AiRequest(null, AiFeature.NUTRITION, null, recipeId, null, AiTrigger.IMPORT,
                outcome, false, false, null, null, null, null, reason, clock.instant()));
    }

    /** The advisory lock makes check and insert atomic across instances. */
    private Reservation reserveRow(AiFeature feature, BiFunction<Boolean, Instant, AiRequest> row, UUID requestId) {
        return transaction.execute(status -> {
            repository.lockFeature(feature);
            Instant now = clock.instant();
            boolean allowed = repository.countCalledLlmSince(feature, startOfDay(now)) < cap(feature);
            return new Reservation(repository.insert(row.apply(allowed, now), requestId), allowed);
        });
    }

    /** @param calledLlm whether the provider was really called; a reserved row that skipped it frees its place */
    public void finish(long requestRowId, AiOutcome outcome, boolean calledLlm, Integer removedPicks, String reason) {
        String trimmed = reason == null || reason.length() <= REASON_LENGTH ? reason : reason.substring(0, REASON_LENGTH);
        repository.finish(requestRowId, outcome, calledLlm, removedPicks, trimmed);
    }

    /** Whether {@code feature} still has room in today's cap; reads only, the place is taken by {@link #reserve}. */
    public boolean dailyCapAvailable(AiFeature feature) {
        return repository.countCalledLlmSince(feature, startOfDay(clock.instant())) < cap(feature);
    }

    /** JSON constraints of the user's generation {@code requestId}; empty for another user's or an unknown id. */
    public Optional<String> constraintsOf(long userId, UUID requestId) {
        return repository.mealPlannerConstraints(userId, requestId);
    }

    public UserAllowance userAllowance(long userId) {
        AiRequestRepository.CountedWindow window = repository.countedAfter(userId, clock.instant().minus(WINDOW));
        int remaining = Math.max(0, HOURLY_LIMIT - window.count());
        return new UserAllowance(remaining, remaining > 0 ? null : window.oldest().plus(WINDOW));
    }

    private int cap(AiFeature feature) {
        return switch (feature) {
            case MEAL_PLANNER -> dailyCap.mealPlanner();
            case NUTRITION -> dailyCap.nutrition();
        };
    }

    private static Instant startOfDay(Instant now) {
        return LocalDate.ofInstant(now, VIETNAM).atStartOfDay(VIETNAM).toInstant();
    }

    private String toJson(Object constraints) {
        if (constraints == null) {
            return null;
        }
        try {
            return json.writeValueAsString(constraints);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("constraints cannot be written as JSON", e);
        }
    }
}
