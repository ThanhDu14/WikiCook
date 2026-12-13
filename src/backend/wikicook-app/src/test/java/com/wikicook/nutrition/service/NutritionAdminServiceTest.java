package com.wikicook.nutrition.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wikicook.ai.quota.AiTrigger;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.domain.RecipeNutrition;
import com.wikicook.nutrition.repository.AdminEstimateQuery;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.nutrition.service.exception.AlreadyQueuedException;
import com.wikicook.nutrition.service.exception.NoEstimateException;
import com.wikicook.nutrition.service.exception.RecipeNotFoundException;
import com.wikicook.nutrition.service.exception.RecipeNotPublishedException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** T061: recalculate, hide and unhide (US7-2, US7-6, FR-024 – FR-026). */
class NutritionAdminServiceTest {

    private static final long RECIPE = 7;
    private static final long ADMIN = 1;
    private static final String FP = "a".repeat(64);

    private final AdminEstimateQuery query = mock(AdminEstimateQuery.class);
    private final EstimationInputBuilder inputs = mock(EstimationInputBuilder.class);
    private final RecipeNutritionRepository rows = mock(RecipeNutritionRepository.class);
    private final NutritionAudit audit = mock(NutritionAudit.class);
    private final NutritionQueue queue = new NutritionQueue(10);
    private final PlatformTransactionManager transactions = mock(PlatformTransactionManager.class);
    private NutritionAdminService service;

    @BeforeEach
    void setUp() {
        service = new NutritionAdminService(query, inputs, rows, queue, audit, transactions,
                Clock.fixed(Instant.parse("2026-12-06T03:00:00Z"), ZoneOffset.UTC));
        EstimationInput input = mock(EstimationInput.class);
        when(input.fingerprint()).thenReturn(FP);
        when(inputs.build(RECIPE)).thenReturn(Optional.of(input));
        when(query.recipeStatus(RECIPE)).thenReturn(Optional.of("PUBLISHED"));
    }

    private static RecipeNutrition rowFor(String fingerprint) {
        RecipeNutrition row = mock(RecipeNutrition.class);
        when(row.inputFingerprint()).thenReturn(fingerprint);
        return row;
    }

    @Test
    void recalculateQueuesOneAdminTaskWithTheActorAndAudits() {
        RecipeNutrition row = rowFor(FP);
        when(rows.findById(RECIPE)).thenReturn(Optional.of(row));

        service.recalculate(RECIPE, ADMIN);

        assertThat(queue.pending()).singleElement().satisfies(task -> {
            assertThat(task.trigger()).isEqualTo(AiTrigger.ADMIN_RECALC);
            assertThat(task.actorId()).isEqualTo(ADMIN);
            assertThat(task.fingerprint()).isEqualTo(FP);
        });
        verify(rows, never()).upsertCalculating(anyLong(), anyString()); // US7-2: the old figures stay
        verify(audit).recalcRequested(ADMIN, RECIPE);
    }

    @Test
    void insideATransactionTheTaskIsQueuedOnlyAfterCommit() { // review of PR #143
        when(rows.findById(RECIPE)).thenReturn(Optional.empty());
        TransactionSynchronizationManager.initSynchronization();
        try {
            service.recalculate(RECIPE, ADMIN);
            assertThat(queue.pending()).isEmpty();

            TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
            assertThat(queue.pending()).singleElement()
                    .satisfies(task -> assertThat(task.recipeId()).isEqualTo(RECIPE));
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void aFullQueueFailsTheEstimateWithQueueFull() {
        NutritionQueue full = new NutritionQueue(0);
        service = new NutritionAdminService(query, inputs, rows, full, audit, transactions,
                Clock.fixed(Instant.parse("2026-12-06T03:00:00Z"), ZoneOffset.UTC));
        when(rows.findById(RECIPE)).thenReturn(Optional.empty());

        service.recalculate(RECIPE, ADMIN);

        verify(rows).markFailedUnlessAvailable(RECIPE, FP, FailureReason.QUEUE_FULL);
    }

    @Test
    void recalculateWithoutARowCreatesACalculatingOne() {
        when(rows.findById(RECIPE)).thenReturn(Optional.empty());

        service.recalculate(RECIPE, ADMIN);

        verify(rows).upsertCalculating(RECIPE, FP);
    }

    @Test
    void recalculateTwiceForTheSameInputIsAlreadyQueued() {
        RecipeNutrition row = rowFor(FP);
        when(rows.findById(RECIPE)).thenReturn(Optional.of(row));
        service.recalculate(RECIPE, ADMIN);

        assertThatThrownBy(() -> service.recalculate(RECIPE, ADMIN)).isInstanceOf(AlreadyQueuedException.class);
        assertThat(queue.size()).isEqualTo(1);
    }

    @Test
    void recalculateRefusesARecipeThatIsNotPublishedOrMissing() {
        when(query.recipeStatus(RECIPE)).thenReturn(Optional.of("ARCHIVED"));
        assertThatThrownBy(() -> service.recalculate(RECIPE, ADMIN)).isInstanceOf(RecipeNotPublishedException.class);

        when(query.recipeStatus(RECIPE)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.recalculate(RECIPE, ADMIN)).isInstanceOf(RecipeNotFoundException.class);
        assertThat(queue.size()).isZero();
    }

    @Test
    void hideStoresTheReasonAndAuditsAndIsIdempotent() {
        when(rows.hide(RECIPE, "Số liệu sai", ADMIN)).thenReturn(1);

        service.hide(RECIPE, ADMIN, "  Số liệu sai ");
        service.hide(RECIPE, ADMIN, "Số liệu sai");

        verify(audit, org.mockito.Mockito.times(2)).hidden(ADMIN, RECIPE, "Số liệu sai");
    }

    @Test
    void hideWithoutAnEstimateIsNoEstimate() {
        when(rows.hide(RECIPE, "Sai", ADMIN)).thenReturn(0);

        assertThatThrownBy(() -> service.hide(RECIPE, ADMIN, "Sai")).isInstanceOf(NoEstimateException.class);
        verify(audit, never()).hidden(anyLong(), anyLong(), anyString());
    }

    @Test
    void hideNeedsAReasonOfAtMost300Characters() {
        assertThatThrownBy(() -> service.hide(RECIPE, ADMIN, "   ")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.hide(RECIPE, ADMIN, "x".repeat(301)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void unhideClearsAndAudits() {
        when(rows.unhide(RECIPE)).thenReturn(1);

        service.unhide(RECIPE, ADMIN);

        verify(audit).unhidden(ADMIN, RECIPE);
    }

    @Test
    void unhideWithoutAnEstimateIsNoEstimate() {
        when(rows.unhide(RECIPE)).thenReturn(0);

        assertThatThrownBy(() -> service.unhide(RECIPE, ADMIN)).isInstanceOf(NoEstimateException.class);
    }
}
