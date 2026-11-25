package com.wikicook.nutrition.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.wikicook.nutrition.NutritionSeed;
import com.wikicook.support.AbstractPostgresIT;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * T010 (reworked by T086): the admin actions of 090 are written through the {@code AuditWriter} of 010, in the
 * caller's transaction (FR-026, research R11).
 */
@SpringBootTest
class NutritionAuditIT extends AbstractPostgresIT {

    @Autowired
    NutritionAudit audit;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    TransactionTemplate transaction;

    private long admin;
    private long recipe;

    @BeforeEach
    void setUp() {
        NutritionSeed seed = new NutritionSeed(jdbc);
        admin = seed.admin();
        recipe = seed.recipeA();
    }

    private List<Map<String, Object>> rows() {
        return jdbc.queryForList("""
                SELECT actor_id, action, target_type, details::text AS details FROM audit_logs
                 WHERE target_type = 'RECIPE' AND target_id = ? ORDER BY id
                """, recipe);
    }

    @Test
    void eachActionWritesOneRow() {
        audit.recalcRequested(admin, recipe);
        audit.hidden(admin, recipe, "Số liệu sai lệch quá nhiều");
        audit.unhidden(admin, recipe);

        List<Map<String, Object>> rows = rows();
        assertThat(rows).extracting(r -> r.get("action")).containsExactly(NutritionAudit.RECALC_REQUESTED,
                NutritionAudit.HIDDEN, NutritionAudit.UNHIDDEN);
        assertThat(rows).extracting(r -> r.get("actor_id")).containsOnly(admin);
        assertThat((String) rows.get(1).get("details")).contains("Số liệu sai lệch quá nhiều");
        assertThat(NutritionAudit.RECALC_REQUESTED).isEqualTo("NUTRITION_RECALC_REQUESTED");
        assertThat(NutritionAudit.HIDDEN).isEqualTo("NUTRITION_HIDDEN");
        assertThat(NutritionAudit.UNHIDDEN).isEqualTo("NUTRITION_UNHIDDEN");
    }

    @Test
    void rollbackLeavesNoRow() {
        assertThatThrownBy(() -> transaction.executeWithoutResult(status -> {
            audit.hidden(admin, recipe, "Sai");
            throw new IllegalStateException("the hide failed");
        })).isInstanceOf(IllegalStateException.class);

        assertThat(rows()).isEmpty();
    }
}
