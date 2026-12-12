package com.wikicook.nutrition.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.nutrition.NutritionSeed;
import com.wikicook.nutrition.domain.EstimateValues;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.support.AbstractPostgresIT;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/** T056: the calorie filter of 020 keeps only displayable estimates in range (US6-1, US6-2, FR-019). */
@SpringBootTest(properties = "wikicook.ai.nutrition.worker-enabled=false")
class CalorieFilterSqlIT extends AbstractPostgresIT {

    private static final String FP = "c".repeat(64);

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    NamedParameterJdbcTemplate named;

    @Autowired
    RecipeNutritionRepository rows;

    private NutritionSeed seed;
    private long at300;
    private long at500;
    private long at520;
    private long at250;
    private long calculating;
    private long failed;
    private long hidden;
    private long noRow;
    private long archived;

    @BeforeEach
    void setUp() {
        seed = new NutritionSeed(jdbc);
        at300 = estimated(300);
        at500 = estimated(500);
        at520 = estimated(520);
        at250 = estimated(250);
        calculating = seed.recipeA();
        rows.upsertCalculating(calculating, FP);
        failed = seed.recipeA();
        rows.upsertCalculating(failed, FP);
        rows.markFailedIfFingerprint(failed, FP, FailureReason.AI_ERROR);
        hidden = estimated(400);
        jdbc.update("UPDATE recipe_nutrition SET is_hidden = true, hidden_reason = 'sai' WHERE recipe_id = ?", hidden);
        noRow = seed.recipeA();
        archived = estimated(400);
        jdbc.update("UPDATE recipes SET status = 'ARCHIVED' WHERE id = ?", archived);
    }

    private long estimated(int kcal) {
        long id = seed.recipeA();
        rows.upsertCalculating(id, FP);
        rows.writeResultIfFingerprint(id, FP, new EstimateValues(kcal, 20, 40, 10, List.of(), false, "{}"),
                Instant.now());
        return id;
    }

    private List<Long> matching(Integer kcalMin, Integer kcalMax) {
        List<Long> ours = List.of(at300, at500, at520, at250, calculating, failed, hidden, noRow, archived);
        MapSqlParameterSource params = CalorieFilterSql.params(kcalMin, kcalMax).addValue("ours", ours);
        return named.queryForList("SELECT r.id FROM recipes r WHERE r.id IN (:ours) AND "
                + CalorieFilterSql.clause("r") + " ORDER BY r.id", params, Long.class);
    }

    @Test
    void rangeIncludesBothBoundsAndOnlyDisplayableEstimates() { // US6-1, US6-2
        assertThat(matching(300, 500)).containsExactly(at300, at500);
    }

    @Test
    void aMissingBoundLeavesThatSideOpen() {
        assertThat(matching(null, 300)).containsExactly(at300, at250);
        assertThat(matching(500, null)).containsExactly(at500, at520);
        assertThat(matching(null, null)).containsExactly(at300, at500, at520, at250);
    }

    @Test
    void neitherClauseLooksAtDietLabels() { // US4-6, FR-019
        assertThat(CalorieFilterSql.clause("r")).doesNotContain("diet_labels");
        assertThat(NutritionVisibilitySql.visible("r", "n")).doesNotContain("diet_labels");
    }

    @Test
    void anAliasThatIsNotAnIdentifierIsRefused() {
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> CalorieFilterSql.clause("r; DROP TABLE x"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
