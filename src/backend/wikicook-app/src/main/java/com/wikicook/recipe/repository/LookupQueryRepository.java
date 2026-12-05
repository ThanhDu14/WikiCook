package com.wikicook.recipe.repository;

import com.wikicook.recipe.dto.EditorOptionsDto.LookupOptionDto;
import com.wikicook.recipe.dto.EditorOptionsDto.UnitOptionDto;
import com.wikicook.recipe.service.RecipeLookups;
import com.wikicook.recipe.service.RecipeLookups.TagKind;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Admin-managed lookup lists for the wizard (cuisines, categories, tags of the three kinds, units) and the facts
 * {@code RecipeValidator} needs about the ids of one document. Read-only JDBC, parameters bound.
 */
@Repository
public class LookupQueryRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public LookupQueryRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<LookupOptionDto> activeCuisines() {
        return options("SELECT id, slug, name FROM cuisines WHERE is_active ORDER BY position, name, id", Map.of());
    }

    public List<LookupOptionDto> activeCategories() {
        return options("SELECT id, slug, name FROM categories WHERE is_active ORDER BY position, name, id", Map.of());
    }

    public List<LookupOptionDto> activeTags(TagKind kind) {
        return options("SELECT id, slug, name FROM tags WHERE kind = :kind AND is_active ORDER BY position, name, id",
                Map.of("kind", kind.name()));
    }

    /** Units have no {@code position}; seed order (id) is the natural one (g, kg, ml, l, ...). */
    public List<UnitOptionDto> activeUnits() {
        return jdbc.query("SELECT id, code, name_vi, requires_quantity FROM units WHERE is_active ORDER BY id",
                (rs, i) -> new UnitOptionDto(rs.getLong("id"), rs.getString("code"), rs.getString("name_vi"),
                        rs.getBoolean("requires_quantity")));
    }

    /**
     * Facts about exactly the given ids. Ingredients count as usable when APPROVED or PROPOSED by {@code authorId}
     * (research R6).
     */
    public RecipeLookups lookupsFor(Collection<Long> cuisineIds, Collection<Long> categoryIds, Collection<Long> tagIds,
                                    Collection<Long> unitIds, Collection<Long> ingredientIds, long authorId) {
        RecipeLookups lookups = new RecipeLookups();
        if (!cuisineIds.isEmpty()) {
            jdbc.query("SELECT id, is_active FROM cuisines WHERE id IN (:ids)", Map.of("ids", cuisineIds),
                    rs -> {
                        lookups.cuisine(rs.getLong("id"), rs.getBoolean("is_active"));
                    });
        }
        if (!categoryIds.isEmpty()) {
            jdbc.query("SELECT id, is_active FROM categories WHERE id IN (:ids)", Map.of("ids", categoryIds),
                    rs -> {
                        lookups.category(rs.getLong("id"), rs.getBoolean("is_active"));
                    });
        }
        if (!tagIds.isEmpty()) {
            jdbc.query("SELECT id, kind, is_active FROM tags WHERE id IN (:ids)", Map.of("ids", tagIds),
                    rs -> {
                        lookups.tag(rs.getLong("id"), TagKind.valueOf(rs.getString("kind")),
                                rs.getBoolean("is_active"));
                    });
        }
        if (!unitIds.isEmpty()) {
            jdbc.query("SELECT id, is_active, requires_quantity FROM units WHERE id IN (:ids)", Map.of("ids", unitIds),
                    rs -> {
                        lookups.unit(rs.getLong("id"), rs.getBoolean("is_active"),
                                rs.getBoolean("requires_quantity"));
                    });
        }
        if (!ingredientIds.isEmpty()) {
            jdbc.query("""
                    SELECT id FROM ingredients
                    WHERE id IN (:ids) AND (status = 'APPROVED' OR (status = 'PROPOSED' AND proposed_by = :author))
                    """, Map.of("ids", ingredientIds, "author", authorId), rs -> {
                        lookups.ingredient(rs.getLong("id"));
                    });
        }
        return lookups;
    }

    private List<LookupOptionDto> options(String sql, Map<String, ?> params) {
        return jdbc.query(sql, params,
                (rs, i) -> new LookupOptionDto(rs.getLong("id"), rs.getString("slug"), rs.getString("name")));
    }
}
