package com.wikicook.recipe.repository;

import com.wikicook.recipe.dto.IngredientSuggestionDto;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * The shared ingredient catalogue as 060 uses it (research R6): suggestions while typing, and finding or creating
 * the row behind a proposed name. Names are compared on {@code f_unaccent(lower(trim()))}, the same expression as
 * {@code chk_ingredients_name_normalized}.
 */
@Repository
public class IngredientCatalogRepository {

    public static final int SUGGEST_LIMIT = 10;

    private final NamedParameterJdbcTemplate jdbc;

    public IngredientCatalogRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * APPROVED ingredients plus the caller's own PROPOSED ones whose normalized name starts with {@code q} or is
     * trigram-similar to it ({@code idx_ingredients_name_trgm}); prefix matches first, then by similarity.
     * {@code %} and {@code _} in {@code q} are literal.
     */
    public List<IngredientSuggestionDto> suggest(String q, long userId) {
        return jdbc.query("""
                WITH t AS (SELECT f_unaccent(lower(trim(:q))) AS term),
                     p AS (SELECT term, replace(replace(replace(term, '\\', '\\\\'), '%', '\\%'), '_', '\\_') || '%'
                                  AS prefix
                           FROM t)
                SELECT i.id, i.name, i.status = 'PROPOSED' AS proposed
                FROM ingredients i, p
                WHERE (i.status = 'APPROVED' OR (i.status = 'PROPOSED' AND i.proposed_by = :user))
                  AND (i.name_normalized LIKE p.prefix ESCAPE '\\' OR i.name_normalized % p.term)
                ORDER BY (i.name_normalized LIKE p.prefix ESCAPE '\\') DESC,
                         similarity(i.name_normalized, p.term) DESC, length(i.name), i.name, i.id
                LIMIT :limit
                """, Map.of("q", q, "user", userId, "limit", SUGGEST_LIMIT),
                (rs, i) -> new IngredientSuggestionDto(rs.getLong("id"), rs.getString("name"),
                        rs.getBoolean("proposed")));
    }

    /** The APPROVED ingredient with this normalized name ({@code uq_ingredients_approved_name}). */
    public Optional<Long> findApprovedByName(String name) {
        return first("""
                SELECT id FROM ingredients
                WHERE name_normalized = f_unaccent(lower(trim(:name))) AND status = 'APPROVED'
                """, Map.of("name", name));
    }

    /** The author's own PROPOSED ingredient with this normalized name, oldest first. */
    public Optional<Long> findProposedByName(String name, long authorId) {
        return first("""
                SELECT id FROM ingredients
                WHERE name_normalized = f_unaccent(lower(trim(:name))) AND status = 'PROPOSED' AND proposed_by = :author
                ORDER BY id LIMIT 1
                """, Map.of("name", name, "author", authorId));
    }

    /** A new PROPOSED row; spec 100 approves it and may correct {@code kind} and the aisle (integration). */
    public long insertProposed(String name, long authorId) {
        return jdbc.queryForObject("""
                INSERT INTO ingredients (name, name_normalized, kind, status, proposed_by)
                VALUES (trim(:name), f_unaccent(lower(trim(:name))), 'OTHER', 'PROPOSED', :author)
                RETURNING id
                """, Map.of("name", name, "author", authorId), Long.class);
    }

    /** Names and status of the given ingredients, for the draft response. */
    public Map<Long, NameAndStatus> namesOf(java.util.Collection<Long> ids) {
        Map<Long, NameAndStatus> names = new java.util.HashMap<>();
        if (ids.isEmpty()) {
            return names;
        }
        jdbc.query("SELECT id, name, status FROM ingredients WHERE id IN (:ids)", Map.of("ids", ids), rs -> {
            names.put(rs.getLong("id"), new NameAndStatus(rs.getString("name"), "PROPOSED".equals(rs.getString("status"))));
        });
        return names;
    }

    public record NameAndStatus(String name, boolean proposed) {
    }

    private Optional<Long> first(String sql, Map<String, ?> params) {
        return jdbc.queryForList(sql, params, Long.class).stream().findFirst();
    }
}
