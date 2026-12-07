package com.wikicook.admin.repository;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Writes dietary change notifications into {@code dietary_notices} ({@code V211__profile_schema_updates.sql},
 * Spec {@code 011 FR-019}) whenever an ingredient is merged, deactivated/rejected, or has an allergen removed.
 */
@Repository
public class DietaryNoticeWriteRepository {

    private static final int MAX_NAME_LENGTH = 100;

    private final NamedParameterJdbcTemplate jdbc;

    public DietaryNoticeWriteRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Inserts {@code INGREDIENT_MERGED} notices for every user currently excluding {@code sourceIngredientId}
     * in {@code user_excluded_ingredients} ({@code V210__dietary_profiles.sql}).
     */
    public int notifyUsersOfMergedIngredient(long sourceIngredientId, String subjectName, String replacementName) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("ingredientId", sourceIngredientId)
                .addValue("subjectName", truncate(subjectName))
                .addValue("replacementName", truncate(replacementName));
        return jdbc.update("""
                INSERT INTO dietary_notices (user_id, kind, subject_name, replacement_name)
                SELECT uei.user_id, 'INGREDIENT_MERGED', :subjectName, :replacementName
                  FROM user_excluded_ingredients uei
                 WHERE uei.ingredient_id = :ingredientId
                """, params);
    }

    /**
     * Inserts {@code INGREDIENT_REMOVED} notices for every user currently excluding {@code ingredientId}
     * in {@code user_excluded_ingredients}.
     */
    public int notifyUsersOfRemovedIngredient(long ingredientId, String subjectName) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("ingredientId", ingredientId)
                .addValue("subjectName", truncate(subjectName));
        return jdbc.update("""
                INSERT INTO dietary_notices (user_id, kind, subject_name, replacement_name)
                SELECT uei.user_id, 'INGREDIENT_REMOVED', :subjectName, NULL
                  FROM user_excluded_ingredients uei
                 WHERE uei.ingredient_id = :ingredientId
                """, params);
    }

    /**
     * Inserts {@code ALLERGEN_REMOVED} notices for every user tracking {@code allergenId} in {@code user_allergens}
     * when that allergen tag is removed from an active master ingredient.
     */
    public int notifyUsersOfRemovedAllergenFromIngredient(long allergenId, String subjectName) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("allergenId", allergenId)
                .addValue("subjectName", truncate(subjectName));
        return jdbc.update("""
                INSERT INTO dietary_notices (user_id, kind, subject_name, replacement_name)
                SELECT ua.user_id, 'ALLERGEN_REMOVED', :subjectName, NULL
                  FROM user_allergens ua
                 WHERE ua.allergen_id = :allergenId
                """, params);
    }

    private static String truncate(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.length() <= MAX_NAME_LENGTH ? trimmed : trimmed.substring(0, MAX_NAME_LENGTH);
    }
}
