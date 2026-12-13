package com.wikicook.nutrition.api;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;

/**
 * The calorie filter of search (020, contracts/integration.md 3.2): an {@code EXISTS} on {@code recipe_nutrition} that
 * keeps only displayable estimates (research R12) between {@code :kcalMin} and {@code :kcalMax}, both included; a null
 * bound leaves that side open (US6-1, US6-2). Search adds it only when the user picked a calorie range. Never looks
 * at {@code diet_labels} (FR-019).
 */
public final class CalorieFilterSql {

    private CalorieFilterSql() {
    }

    /**
     * @param recipeAlias alias of {@code recipes} in the caller's query
     * @return a condition to put after {@code WHERE} or {@code AND}, with the parameters of {@link #params}
     */
    public static String clause(String recipeAlias) {
        String r = NutritionVisibilitySql.alias(recipeAlias);
        return "EXISTS (SELECT 1 FROM recipe_nutrition cf_n WHERE cf_n.recipe_id = " + r + ".id AND "
                + NutritionVisibilitySql.visible(r, "cf_n")
                + " AND (CAST(:kcalMin AS integer) IS NULL OR cf_n.kcal >= CAST(:kcalMin AS integer))"
                + " AND (CAST(:kcalMax AS integer) IS NULL OR cf_n.kcal <= CAST(:kcalMax AS integer)))";
    }

    public static MapSqlParameterSource params(Integer kcalMin, Integer kcalMax) {
        return new MapSqlParameterSource("kcalMin", kcalMin).addValue("kcalMax", kcalMax);
    }
}
