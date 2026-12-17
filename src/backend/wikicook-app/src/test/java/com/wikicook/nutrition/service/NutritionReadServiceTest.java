package com.wikicook.nutrition.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.nutrition.domain.DietLabel;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.domain.IngredientKind;
import com.wikicook.nutrition.domain.NutritionStatus;
import com.wikicook.nutrition.domain.RecipeNutrition;
import com.wikicook.nutrition.dto.NutritionState;
import com.wikicook.nutrition.dto.RecipeNutritionDto;
import com.wikicook.nutrition.repository.PublishedRecipeQuery;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.nutrition.service.exception.RecipeNotFoundException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** T037: what a reader sees for each stored state (data-model.md section 4, US1-1, US1-4, US1-5, US7-4). */
class NutritionReadServiceTest {

    private static final long RECIPE = 42;
    private static final Instant COMPUTED = Instant.parse("2026-11-25T03:00:00Z");
    private static final String EXCLUDED = "{\"toTaste\":[\"Muối\"],\"optional\":[\"Ngò\"]}";

    private final PublishedRecipeQuery recipes = mock(PublishedRecipeQuery.class);
    private final RecipeNutritionRepository rows = mock(RecipeNutritionRepository.class);
    private final EstimationInputBuilder catalogue = mock(EstimationInputBuilder.class);
    private final NutritionReadService service =
            new NutritionReadService(recipes, rows, catalogue, new ObjectMapper());

    @BeforeEach
    void published() {
        when(recipes.servingsOfPublished(RECIPE)).thenReturn(Optional.of(4));
        when(catalogue.catalogueFacts(RECIPE)).thenReturn(new CatalogueFacts(Set.of(), Set.of()));
    }

    private static RecipeNutrition row(NutritionStatus status, boolean lowConfidence, boolean hidden,
                                       FailureReason lastError) {
        boolean numbers = status == NutritionStatus.AVAILABLE;
        return new RecipeNutrition(RECIPE, status, numbers ? 520 : null, numbers ? 30 : null, numbers ? 60 : null,
                numbers ? 15 : null, numbers ? List.of(DietLabel.DAIRY_FREE) : List.of(), lowConfidence,
                numbers ? EXCLUDED : null, "a".repeat(64), lastError, hidden, hidden ? "Số liệu sai" : null,
                hidden ? 9L : null, numbers ? COMPUTED : null, COMPUTED, COMPUTED);
    }

    private void stored(RecipeNutrition row) {
        when(rows.findById(RECIPE)).thenReturn(Optional.ofNullable(row));
    }

    private static void assertNoNumbers(RecipeNutritionDto dto) {
        assertThat(dto.kcal()).isNull();
        assertThat(dto.proteinG()).isNull();
        assertThat(dto.carbsG()).isNull();
        assertThat(dto.fatG()).isNull();
        assertThat(dto.dietLabels()).isEmpty();
        assertThat(dto.excluded().toTaste()).isEmpty();
        assertThat(dto.excluded().optional()).isEmpty();
        assertThat(dto.lowConfidence()).isFalse();
        assertThat(dto.computedAt()).isNull();
    }

    @Test
    void noRowIsNoData() {
        stored(null);

        RecipeNutritionDto dto = service.getForRecipe(RECIPE);

        assertThat(dto.recipeId()).isEqualTo(RECIPE);
        assertThat(dto.state()).isEqualTo(NutritionState.NO_DATA);
        assertNoNumbers(dto);
    }

    @Test
    void calculatingHasNoNumbers() { // US1-3
        stored(row(NutritionStatus.CALCULATING, false, false, null));

        RecipeNutritionDto dto = service.getForRecipe(RECIPE);

        assertThat(dto.state()).isEqualTo(NutritionState.CALCULATING);
        assertNoNumbers(dto);
    }

    @Test
    void availableHasTheFourNumbersServingsLabelsAndExclusions() { // US1-1
        stored(row(NutritionStatus.AVAILABLE, false, false, null));

        RecipeNutritionDto dto = service.getForRecipe(RECIPE);

        assertThat(dto.state()).isEqualTo(NutritionState.AVAILABLE);
        assertThat(dto.servings()).isEqualTo(4);
        assertThat(dto.kcal()).isEqualTo(520);
        assertThat(dto.proteinG()).isEqualTo(30);
        assertThat(dto.carbsG()).isEqualTo(60);
        assertThat(dto.fatG()).isEqualTo(15);
        assertThat(dto.dietLabels()).containsExactly(DietLabel.DAIRY_FREE);
        assertThat(dto.lowConfidence()).isFalse();
        assertThat(dto.excluded().optional()).containsExactly("Ngò");
        assertThat(dto.computedAt()).isEqualTo(COMPUTED);
    }

    @Test
    void lowConfidenceNamesTheToTasteIngredients() { // US1-5
        stored(row(NutritionStatus.AVAILABLE, true, false, null));

        RecipeNutritionDto dto = service.getForRecipe(RECIPE);

        assertThat(dto.lowConfidence()).isTrue();
        assertThat(dto.excluded().toTaste()).containsExactly("Muối");
    }

    @Test
    void failedIsNoDataWithoutAnyReason() { // US1-4
        stored(row(NutritionStatus.FAILED, false, false, FailureReason.AI_ERROR));

        RecipeNutritionDto dto = service.getForRecipe(RECIPE);

        assertThat(dto.state()).isEqualTo(NutritionState.NO_DATA);
        assertNoNumbers(dto);
        assertThat(dto.toString()).doesNotContain("AI_ERROR");
    }

    @Test
    void hiddenIsNoDataWithoutAiLabels() { // US7-4: whatever the status
        stored(row(NutritionStatus.AVAILABLE, true, true, null));

        RecipeNutritionDto dto = service.getForRecipe(RECIPE);

        assertThat(dto.state()).isEqualTo(NutritionState.NO_DATA);
        assertNoNumbers(dto);
        assertThat(dto.toString()).doesNotContain("Số liệu sai");
    }

    @Test
    void anUnreadableExclusionListIsEmpty() {
        RecipeNutrition broken = row(NutritionStatus.AVAILABLE, false, false, null);
        stored(new RecipeNutrition(RECIPE, broken.status(), 520, 30, 60, 15, List.of(), false, "not json",
                broken.inputFingerprint(), null, false, null, null, COMPUTED, COMPUTED, COMPUTED));

        RecipeNutritionDto dto = service.getForRecipe(RECIPE);

        assertThat(dto.state()).isEqualTo(NutritionState.AVAILABLE);
        assertThat(dto.excluded().toTaste()).isEmpty();
        assertThat(dto.excluded().optional()).isEmpty();
    }

    @Test
    void anUnpublishedOrMissingRecipeIsNotFound() {
        when(recipes.servingsOfPublished(RECIPE)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getForRecipe(RECIPE)).isInstanceOf(RecipeNotFoundException.class);
        verifyNoInteractions(rows);
    }

    @Test
    void aLabelThatTheCatalogueNowContradictsIsNotShown() { // FR-011, SC-004: milk linked after the estimate
        stored(row(NutritionStatus.AVAILABLE, false, false, null));
        when(catalogue.catalogueFacts(RECIPE)).thenReturn(new CatalogueFacts(Set.of("MILK"), Set.of()));

        RecipeNutritionDto dto = service.getForRecipe(RECIPE);

        assertThat(dto.kcal()).isEqualTo(520);
        assertThat(dto.dietLabels()).isEmpty();
    }

    @Test
    void aLabelThatTheCatalogueKindNowContradictsIsNotShown() { // FR-011: an ingredient re-classified as DAIRY
        stored(row(NutritionStatus.AVAILABLE, false, false, null));
        when(catalogue.catalogueFacts(RECIPE)).thenReturn(new CatalogueFacts(Set.of(), Set.of(IngredientKind.DAIRY)));

        assertThat(service.getForRecipe(RECIPE).dietLabels()).isEmpty();
    }
}
