package com.wikicook.nutrition.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.ai.AiOverloadedException;
import com.wikicook.ai.AiUnavailableException;
import com.wikicook.ai.config.AiProperties;
import com.wikicook.ai.llm.CancellationToken;
import com.wikicook.ai.llm.LlmClient;
import com.wikicook.ai.llm.LlmRequest;
import com.wikicook.ai.llm.LlmResult;
import com.wikicook.ai.quota.AiFeature;
import com.wikicook.ai.quota.AiOutcome;
import com.wikicook.ai.quota.AiQuotaService;
import com.wikicook.ai.quota.AiTrigger;
import com.wikicook.ai.quota.Reservation;
import com.wikicook.nutrition.config.NutritionProperties;
import com.wikicook.nutrition.domain.DietLabel;
import com.wikicook.nutrition.domain.EstimateValues;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.domain.IngredientKind;
import com.wikicook.support.MutableClock;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.mockito.ArgumentCaptor;

/** T029: one estimate from input to stored row (research R7–R9, FR-006, FR-012, FR-020). */
@ExtendWith(OutputCaptureExtension.class)
class EstimationServiceTest {

    private static final long RECIPE = 42;
    private static final String FP = "a".repeat(64);
    private static final Instant NOW = Instant.parse("2026-11-25T03:00:00Z");
    private static final Duration TIMEOUT = Duration.ofSeconds(60);
    private static final String VALID = """
            {"kcal": 2080, "protein_g": 120, "carbs_g": 240, "fat_g": 60, "diet_labels": ["DAIRY_FREE"]}""";

    private final EstimationInputBuilder inputs = mock(EstimationInputBuilder.class);
    private final LlmClient llm = mock(LlmClient.class);
    private final AiQuotaService quota = mock(AiQuotaService.class);
    private final com.wikicook.nutrition.repository.RecipeNutritionRepository rows =
            mock(com.wikicook.nutrition.repository.RecipeNutritionRepository.class);
    private final MutableClock clock = new MutableClock();
    private EstimationService service;

    @BeforeEach
    void setUp() {
        clock.set(NOW);
        AiProperties properties = new AiProperties(com.wikicook.ai.config.AiMode.MOCK, null, "http://localhost",
                new AiProperties.Llm("test", TIMEOUT), new AiProperties.Embedding("e", 768, Duration.ofSeconds(30),
                false, 50, Duration.ZERO, 0), new AiProperties.DailyCap(100, 0.7, 0.3));
        service = new EstimationService(inputs,
                new NutritionPromptBuilder(new NutritionProperties(5000, Duration.ZERO, "v1", true)),
                llm, new NutritionValidator(), quota, rows, new LlmPacer(Duration.ZERO, clock, d -> { }),
                properties, clock, new ObjectMapper());
        when(quota.reserveForRecipe(any(), any(), anyLong(), any())).thenReturn(new Reservation(7, true));
        when(rows.writeResultIfFingerprint(anyLong(), anyString(), any(), any())).thenReturn(1);
        when(rows.markFailedIfFingerprint(anyLong(), anyString(), any())).thenReturn(1);
    }

    private static EstimationInput input(Integer servings, List<String> toTaste, List<String> optional,
                                         boolean withIngredients) {
        List<EstimationInput.IncludedIngredient> included = withIngredients
                ? List.of(new EstimationInput.IncludedIngredient("Bánh phở", new BigDecimal("400"), "gam"))
                : List.of();
        return new EstimationInput(servings, included, toTaste, optional,
                new CatalogueFacts(Set.of("GLUTEN"), Set.of(IngredientKind.PLANT)), FP);
    }

    private void given(EstimationInput input) {
        when(inputs.build(RECIPE)).thenReturn(Optional.of(input));
    }

    private void reply(String text) {
        when(llm.complete(any(), any(), any())).thenReturn(new LlmResult(text, "fake"));
    }

    private static NutritionTask task(AiTrigger trigger) {
        return new NutritionTask(RECIPE, FP, trigger, null, NOW);
    }

    @Test
    void successStoresValuesLabelsAndExclusions() { // US2-2, FR-012, FR-013
        given(input(4, List.of("Muối"), List.of("Ngò"), true));
        reply(VALID);

        service.process(task(AiTrigger.APPROVAL));

        verify(quota).reserveForRecipe(AiFeature.NUTRITION, AiTrigger.APPROVAL, RECIPE, null);
        verify(llm).complete(any(LlmRequest.class), eq(TIMEOUT), any(CancellationToken.class));
        ArgumentCaptor<EstimateValues> values = ArgumentCaptor.forClass(EstimateValues.class);
        verify(rows).writeResultIfFingerprint(eq(RECIPE), eq(FP), values.capture(), eq(NOW));
        assertThat(values.getValue().kcal()).isEqualTo(520);
        assertThat(values.getValue().proteinG()).isEqualTo(30);
        assertThat(values.getValue().carbsG()).isEqualTo(60);
        assertThat(values.getValue().fatG()).isEqualTo(15);
        assertThat(values.getValue().dietLabels()).containsExactly(DietLabel.DAIRY_FREE);
        assertThat(values.getValue().lowConfidence()).isTrue();
        assertThat(values.getValue().excludedJson()).isEqualTo("{\"toTaste\":[\"Muối\"],\"optional\":[\"Ngò\"]}");
        verify(quota).finish(7, AiOutcome.SUCCESS, true, null, null);
    }

    @Test
    void noToTasteMeansNormalConfidence() {
        given(input(4, List.of(), List.of(), true));
        reply(VALID);

        service.process(task(AiTrigger.IMPORT));

        ArgumentCaptor<EstimateValues> values = ArgumentCaptor.forClass(EstimateValues.class);
        verify(rows).writeResultIfFingerprint(eq(RECIPE), eq(FP), values.capture(), eq(NOW));
        assertThat(values.getValue().lowConfidence()).isFalse();
        assertThat(values.getValue().excludedJson()).isEqualTo("{\"toTaste\":[],\"optional\":[]}");
    }

    @Test
    void providerErrorFailsWithAiError() { // US2-4
        given(input(4, List.of(), List.of(), true));
        when(llm.complete(any(), any(), any())).thenThrow(new AiUnavailableException("Gemini returned HTTP 503"));

        service.process(task(AiTrigger.APPROVAL));

        verify(rows).markFailedIfFingerprint(RECIPE, FP, FailureReason.AI_ERROR);
        verify(quota).finish(7, AiOutcome.FAILED, true, null, "AI_ERROR");
        verify(llm, times(1)).complete(any(), any(), any()); // FR-006: no second call
    }

    @Test
    void overloadedProviderIsAskedAgainWithinTheSameAttempt() { // FR-006: HTTP 503 means nothing was processed
        given(input(4, List.of(), List.of(), true));
        when(llm.complete(any(), any(), any())).thenThrow(new AiOverloadedException("Gemini returned HTTP 503"))
                .thenReturn(new LlmResult(VALID, "fake"));

        service.process(task(AiTrigger.APPROVAL));

        verify(llm, times(2)).complete(any(), any(), any());
        verify(quota, times(1)).reserveForRecipe(any(), any(), anyLong(), any());
        verify(quota).finish(7, AiOutcome.SUCCESS, true, null, null);
    }

    @Test
    void providerThatStaysOverloadedFailsAfterThreeSends() {
        given(input(4, List.of(), List.of(), true));
        when(llm.complete(any(), any(), any())).thenThrow(new AiOverloadedException("Gemini returned HTTP 503"));

        service.process(task(AiTrigger.APPROVAL));

        verify(llm, times(3)).complete(any(), any(), any());
        verify(rows).markFailedIfFingerprint(RECIPE, FP, FailureReason.AI_ERROR);
        verify(quota).finish(7, AiOutcome.FAILED, true, null, "AI_ERROR");
    }

    @Test
    void overloadedProviderIsNotAskedAgainOnceTheTimeoutIsUsedUp() {
        given(input(4, List.of(), List.of(), true));
        when(llm.complete(any(), any(), any())).thenAnswer(invocation -> {
            clock.advance(TIMEOUT);
            throw new AiOverloadedException("Gemini returned HTTP 503");
        });

        service.process(task(AiTrigger.APPROVAL));

        verify(llm, times(1)).complete(any(), any(), any());
        verify(quota).finish(7, AiOutcome.TIMEOUT, true, null, "TIMEOUT");
    }

    @Test
    void providerErrorLogsWhyTheAiFailed(CapturedOutput output) { // 090 acceptance F5: AI_ERROR had no cause in logs
        given(input(4, List.of(), List.of(), true));
        when(llm.complete(any(), any(), any())).thenThrow(new AiUnavailableException("Gemini returned HTTP 503"));

        service.process(task(AiTrigger.APPROVAL));

        assertThat(output.getOut()).contains("WARN").contains("recipe " + RECIPE).contains("Gemini returned HTTP 503");
    }

    @Test
    void noAnswerWithinTheTimeoutFailsWithTimeout() { // edge case "AI takes longer than 60 s"
        given(input(4, List.of(), List.of(), true));
        when(llm.complete(any(), any(), any())).thenAnswer(invocation -> {
            clock.advance(TIMEOUT.plusSeconds(1));
            throw new AiUnavailableException("Gemini did not answer in time");
        });

        service.process(task(AiTrigger.APPROVAL));

        verify(rows).markFailedIfFingerprint(RECIPE, FP, FailureReason.TIMEOUT);
        verify(quota).finish(7, AiOutcome.TIMEOUT, true, null, "TIMEOUT");
    }

    @Test
    void rejectedReplyFailsWithTheValidatorReason() { // US3-6
        given(input(4, List.of(), List.of(), true));
        reply("Xin lỗi, tôi không biết.");

        service.process(task(AiTrigger.APPROVAL));

        verify(rows).markFailedIfFingerprint(RECIPE, FP, FailureReason.MALFORMED);
        verify(rows, never()).writeResultIfFingerprint(anyLong(), anyString(), any(), any());
        verify(quota).finish(7, AiOutcome.REJECTED, true, null, "MALFORMED");
        verify(llm, times(1)).complete(any(), any(), any());
    }

    @Test
    void usedUpCapNeverCallsTheLlm() { // FR-020
        given(input(4, List.of(), List.of(), true));
        when(quota.reserveForRecipe(any(), any(), anyLong(), any())).thenReturn(new Reservation(8, false));

        service.process(task(AiTrigger.IMPORT));

        verifyNoInteractions(llm);
        verify(rows).markFailedIfFingerprint(RECIPE, FP, FailureReason.USAGE_CAP);
        verify(quota).finish(8, AiOutcome.QUOTA_CAP, false, null, "USAGE_CAP");
    }

    @Test
    void nothingIncludedNeverCallsTheLlm() { // edge case "only to-taste ingredients"
        given(input(2, List.of("Muối", "Tiêu"), List.of(), false));

        service.process(task(AiTrigger.APPROVAL));

        verifyNoInteractions(llm);
        verify(rows).markFailedIfFingerprint(RECIPE, FP, FailureReason.NOTHING_TO_ESTIMATE);
        verify(quota).finish(7, AiOutcome.FAILED, false, null, "NOTHING_TO_ESTIMATE");
    }

    @Test
    void noServingsNeverCallsTheLlm() {
        given(input(null, List.of(), List.of(), true));

        service.process(task(AiTrigger.APPROVAL));

        verifyNoInteractions(llm);
        verify(rows).markFailedIfFingerprint(RECIPE, FP, FailureReason.NO_SERVINGS);
        verify(quota).finish(7, AiOutcome.FAILED, false, null, "NO_SERVINGS");
    }

    @Test
    void aResultForAnOlderVersionIsDropped() { // research R5
        given(input(4, List.of(), List.of(), true));
        reply(VALID);
        when(rows.writeResultIfFingerprint(anyLong(), anyString(), any(), any())).thenReturn(0);

        service.process(task(AiTrigger.APPROVAL));

        verify(quota).finish(7, AiOutcome.SUCCESS, true, null, "STALE");
    }

    @Test
    void aRecipeChangedSinceQueuedIsNotSentToTheLlm() {
        given(new EstimationInput(4, input(4, List.of(), List.of(), true).included(), List.of(), List.of(),
                new CatalogueFacts(Set.of(), Set.of()), "b".repeat(64)));

        service.process(task(AiTrigger.APPROVAL));

        verifyNoInteractions(llm, quota);
        verify(rows).markFailedIfFingerprint(RECIPE, FP, FailureReason.STALE);
    }

    @Test
    void aDeletedRecipeIsSkipped() {
        when(inputs.build(RECIPE)).thenReturn(Optional.empty());

        service.process(task(AiTrigger.APPROVAL));

        verifyNoInteractions(llm, quota, rows);
    }
}
