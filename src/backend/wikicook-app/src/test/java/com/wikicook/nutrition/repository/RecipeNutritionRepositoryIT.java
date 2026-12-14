package com.wikicook.nutrition.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.nutrition.NutritionSeed;
import com.wikicook.nutrition.domain.DietLabel;
import com.wikicook.nutrition.domain.EstimateValues;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.domain.NutritionStatus;
import com.wikicook.nutrition.domain.RecipeNutrition;
import com.wikicook.support.AbstractPostgresIT;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/** T014: the writes of research R4, R5 and R6, each one guarded by SQL instead of code. */
@SpringBootTest
class RecipeNutritionRepositoryIT extends AbstractPostgresIT {

    private static final String FP1 = "1".repeat(64);
    private static final String FP2 = "2".repeat(64);
    private static final Instant NOW = Instant.parse("2026-11-25T03:00:00Z");
    private static final EstimateValues VALUES = new EstimateValues(520, 30, 60, 15,
            List.of(DietLabel.DAIRY_FREE, DietLabel.NUT_FREE), true, "{\"toTaste\": [\"Muối\"], \"optional\": []}");

    @Autowired
    RecipeNutritionRepository repository;

    @Autowired
    JdbcTemplate jdbc;

    private NutritionSeed seed;
    private long recipe;

    @BeforeEach
    void setUp() {
        seed = new NutritionSeed(jdbc);
        recipe = seed.recipeA();
    }

    @Test
    void noRowIsEmpty() {
        assertThat(repository.findById(recipe)).isEmpty();
    }

    @Test
    void upsertCalculatingCreatesTheRow() {
        repository.upsertCalculating(recipe, FP1);

        RecipeNutrition row = repository.findById(recipe).orElseThrow();
        assertThat(row.status()).isEqualTo(NutritionStatus.CALCULATING);
        assertThat(row.inputFingerprint()).isEqualTo(FP1);
        assertThat(row.kcal()).isNull();
        assertThat(row.dietLabels()).isEmpty();
        assertThat(row.createdAt()).isNotNull();
    }

    @Test
    void writeResultStoresEverything() {
        repository.upsertCalculating(recipe, FP1);

        assertThat(repository.writeResultIfFingerprint(recipe, FP1, VALUES, NOW)).isEqualTo(1);

        RecipeNutrition row = repository.findById(recipe).orElseThrow();
        assertThat(row.status()).isEqualTo(NutritionStatus.AVAILABLE);
        assertThat(row.kcal()).isEqualTo(520);
        assertThat(row.proteinG()).isEqualTo(30);
        assertThat(row.carbsG()).isEqualTo(60);
        assertThat(row.fatG()).isEqualTo(15);
        assertThat(row.dietLabels()).containsExactly(DietLabel.DAIRY_FREE, DietLabel.NUT_FREE);
        assertThat(row.lowConfidence()).isTrue();
        assertThat(row.excludedIngredients()).contains("Muối");
        assertThat(row.lastError()).isNull();
        assertThat(row.computedAt()).isEqualTo(NOW);
    }

    @Test
    void upsertClearsOldValuesButKeepsHidden() { // US5-1, FR-025
        long admin = seed.admin();
        repository.upsertCalculating(recipe, FP1);
        repository.writeResultIfFingerprint(recipe, FP1, VALUES, NOW);
        jdbc.update("""
                UPDATE recipe_nutrition SET is_hidden = true, hidden_reason = 'Sai', hidden_by = ? WHERE recipe_id = ?
                """, admin, recipe);
        Instant updatedBefore = repository.findById(recipe).orElseThrow().updatedAt();

        repository.upsertCalculating(recipe, FP2);

        RecipeNutrition row = repository.findById(recipe).orElseThrow();
        assertThat(row.status()).isEqualTo(NutritionStatus.CALCULATING);
        assertThat(row.inputFingerprint()).isEqualTo(FP2);
        assertThat(row.kcal()).isNull();
        assertThat(row.proteinG()).isNull();
        assertThat(row.dietLabels()).isEmpty();
        assertThat(row.lowConfidence()).isFalse();
        assertThat(row.excludedIngredients()).isNull();
        assertThat(row.hidden()).isTrue();
        assertThat(row.hiddenReason()).isEqualTo("Sai");
        assertThat(row.hiddenBy()).isEqualTo(admin);
        assertThat(row.updatedAt()).isAfterOrEqualTo(updatedBefore);
    }

    @Test
    void staleResultWritesNothing() { // research R5
        repository.upsertCalculating(recipe, FP1);
        repository.upsertCalculating(recipe, FP2);

        assertThat(repository.writeResultIfFingerprint(recipe, FP1, VALUES, NOW)).isZero();
        assertThat(repository.markFailedIfFingerprint(recipe, FP1, FailureReason.AI_ERROR)).isZero();

        RecipeNutrition row = repository.findById(recipe).orElseThrow();
        assertThat(row.status()).isEqualTo(NutritionStatus.CALCULATING);
        assertThat(row.kcal()).isNull();
    }

    @Test
    void markFailedRecordsTheReason() {
        repository.upsertCalculating(recipe, FP1);

        assertThat(repository.markFailedIfFingerprint(recipe, FP1, FailureReason.MACRO_MISMATCH)).isEqualTo(1);

        RecipeNutrition row = repository.findById(recipe).orElseThrow();
        assertThat(row.status()).isEqualTo(NutritionStatus.FAILED);
        assertThat(row.lastError()).isEqualTo(FailureReason.MACRO_MISMATCH);
    }

    @Test
    void interruptedOnlyTouchesCalculatingRows() { // research R4
        long available = seed.recipeB();
        repository.upsertCalculating(recipe, FP1);
        repository.upsertCalculating(available, FP2);
        repository.writeResultIfFingerprint(available, FP2, VALUES, NOW);

        assertThat(repository.markAllCalculatingInterrupted()).isGreaterThanOrEqualTo(1);

        RecipeNutrition interrupted = repository.findById(recipe).orElseThrow();
        assertThat(interrupted.status()).isEqualTo(NutritionStatus.FAILED);
        assertThat(interrupted.lastError()).isEqualTo(FailureReason.INTERRUPTED);
        assertThat(repository.findById(available).orElseThrow().status()).isEqualTo(NutritionStatus.AVAILABLE);
    }

    @Test
    void timestampsAreRead() {
        repository.upsertCalculating(recipe, FP1);
        RecipeNutrition row = repository.findById(recipe).orElseThrow();
        assertThat(row.updatedAt()).isCloseTo(Instant.now(), org.assertj.core.api.Assertions.within(1,
                ChronoUnit.MINUTES));
    }

    @Test
    void anUpsertMovesUpdatedAtAndKeepsCreatedAt() { // T091
        repository.upsertCalculating(recipe, FP1);
        jdbc.update("UPDATE recipe_nutrition SET created_at = now() - interval '2 hours',"
                + " updated_at = now() - interval '1 hour' WHERE recipe_id = ?", recipe);
        RecipeNutrition before = repository.findById(recipe).orElseThrow();

        repository.upsertCalculating(recipe, FP2);
        RecipeNutrition after = repository.findById(recipe).orElseThrow();

        assertThat(after.createdAt()).isEqualTo(before.createdAt());
        assertThat(after.updatedAt()).isAfter(before.updatedAt().plus(30, ChronoUnit.MINUTES));
    }
}
