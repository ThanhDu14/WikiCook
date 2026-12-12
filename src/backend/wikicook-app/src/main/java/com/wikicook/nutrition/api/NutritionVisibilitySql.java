package com.wikicook.nutrition.api;

import java.util.regex.Pattern;

/**
 * The one definition of a <b>displayable</b> estimate (research R12): a published recipe whose row is
 * {@code AVAILABLE} and not hidden. Used by the nutrition block, the diet labels, the meal planner totals (030) and the
 * calorie filter (020), so "hidden" or "archived" means "no data" everywhere (FR-021, FR-022, FR-025). Never looks at
 * {@code diet_labels} (FR-019).
 */
public final class NutritionVisibilitySql {

    private static final Pattern ALIAS = Pattern.compile("[A-Za-z_][A-Za-z0-9_]{0,30}");

    private NutritionVisibilitySql() {
    }

    /**
     * @param recipeAlias    alias of {@code recipes} in the caller's query
     * @param nutritionAlias alias of {@code recipe_nutrition}, joined on {@code recipe_id}
     * @return a condition without parameters, to put after {@code WHERE} or {@code AND}
     */
    public static String visible(String recipeAlias, String nutritionAlias) {
        String r = alias(recipeAlias);
        String n = alias(nutritionAlias);
        return "(" + r + ".status = 'PUBLISHED' AND " + n + ".status = 'AVAILABLE' AND NOT " + n + ".is_hidden)";
    }

    /** Aliases are pasted into SQL, so only plain identifiers are accepted. */
    static String alias(String value) {
        if (value == null || !ALIAS.matcher(value).matches()) {
            throw new IllegalArgumentException("Not an SQL alias: " + value);
        }
        return value;
    }
}
