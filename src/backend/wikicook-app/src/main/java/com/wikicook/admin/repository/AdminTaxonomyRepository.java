package com.wikicook.admin.repository;

import com.wikicook.admin.domain.TaxonomyKind;
import com.wikicook.admin.dto.AllergenChipDto;
import com.wikicook.admin.dto.TaxonomyItemDto;
import com.wikicook.admin.dto.TaxonomyLookupsDto;
import com.wikicook.admin.dto.TaxonomyLookupsDto.AisleCategoryOptionDto;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * JDBC repository for master taxonomy CRUD across {@code categories}, {@code cuisines}, {@code tags},
 * and {@code ingredients} ({@code US4}, {@code AD08-Taxonomy}).
 */
@Repository
public class AdminTaxonomyRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public AdminTaxonomyRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public TaxonomyLookupsDto loadLookups() {
        List<AllergenChipDto> allergens = jdbc.query(
                "SELECT id, code, name_vi FROM allergens ORDER BY id ASC",
                new MapSqlParameterSource(),
                (rs, i) -> new AllergenChipDto(rs.getLong("id"), rs.getString("code"), rs.getString("name_vi")));

        List<AisleCategoryOptionDto> aisles = jdbc.query(
                "SELECT id, code, name_vi FROM aisle_categories ORDER BY position ASC, id ASC",
                new MapSqlParameterSource(),
                (rs, i) -> new AisleCategoryOptionDto(
                        rs.getLong("id"), rs.getString("code"), rs.getString("name_vi")));

        return new TaxonomyLookupsDto(allergens, aisles);
    }

    public List<TaxonomyItemDto> findItems(
            TaxonomyKind taxonomyKind,
            String query,
            Boolean active,
            String subKind,
            int page,
            int size) {
        MapSqlParameterSource params = filterParams(query, active, subKind)
                .addValue("limit", size)
                .addValue("offset", (long) page * size);

        return switch (taxonomyKind) {
            case CATEGORY -> queryCategoryOrCuisine("categories", "category_id", TaxonomyKind.CATEGORY, params);
            case CUISINE -> queryCategoryOrCuisine("cuisines", "cuisine_id", TaxonomyKind.CUISINE, params);
            case TAG -> queryTags(params);
            case INGREDIENT -> queryIngredients(params);
        };
    }

    public long countItems(TaxonomyKind taxonomyKind, String query, Boolean active, String subKind) {
        MapSqlParameterSource params = filterParams(query, active, subKind);
        String sql = switch (taxonomyKind) {
            case CATEGORY -> """
                    SELECT COUNT(*) FROM categories t
                     WHERE (:active IS NULL OR t.is_active = :active)
                       AND (:query IS NULL OR f_unaccent(lower(t.name)) LIKE '%' || f_unaccent(lower(:query)) || '%' ESCAPE '\\')
                    """;
            case CUISINE -> """
                    SELECT COUNT(*) FROM cuisines t
                     WHERE (:active IS NULL OR t.is_active = :active)
                       AND (:query IS NULL OR f_unaccent(lower(t.name)) LIKE '%' || f_unaccent(lower(:query)) || '%' ESCAPE '\\')
                    """;
            case TAG -> """
                    SELECT COUNT(*) FROM tags t
                     WHERE (:active IS NULL OR t.is_active = :active)
                       AND (:subKind IS NULL OR t.kind = :subKind)
                       AND (:query IS NULL OR f_unaccent(lower(t.name)) LIKE '%' || f_unaccent(lower(:query)) || '%' ESCAPE '\\')
                    """;
            case INGREDIENT -> """
                    SELECT COUNT(*) FROM ingredients i
                     WHERE i.status = 'APPROVED'
                       AND (:active IS NULL OR i.is_active = :active)
                       AND (:subKind IS NULL OR i.kind = :subKind)
                       AND (:query IS NULL OR i.name_normalized LIKE '%' || f_unaccent(lower(:query)) || '%' ESCAPE '\\')
                    """;
        };
        Long count = jdbc.queryForObject(sql, params, Long.class);
        return count != null ? count : 0L;
    }

    public Optional<TaxonomyItemDto> findItemById(TaxonomyKind taxonomyKind, long id) {
        MapSqlParameterSource params = new MapSqlParameterSource("id", id);
        return switch (taxonomyKind) {
            case CATEGORY -> findCategoryOrCuisineById("categories", "category_id", TaxonomyKind.CATEGORY, params);
            case CUISINE -> findCategoryOrCuisineById("cuisines", "cuisine_id", TaxonomyKind.CUISINE, params);
            case TAG -> findTagById(params);
            case INGREDIENT -> findApprovedIngredientById(params);
        };
    }

    public boolean existsCategoryOrCuisineDuplicate(
            TaxonomyKind kind, String name, String slug, long excludeId) {
        String table = kind == TaxonomyKind.CATEGORY ? "categories" : "cuisines";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("name", name.trim())
                .addValue("slug", slug)
                .addValue("excludeId", excludeId);
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM " + table
                        + " WHERE (f_unaccent(lower(trim(name))) = f_unaccent(lower(trim(:name))) OR slug = :slug)"
                        + " AND id <> :excludeId",
                params,
                Integer.class);
        return count != null && count > 0;
    }

    public boolean existsTagDuplicate(String subKind, String name, String slug, long excludeId) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("kind", subKind)
                .addValue("name", name.trim())
                .addValue("slug", slug)
                .addValue("excludeId", excludeId);
        Integer count = jdbc.queryForObject("""
                SELECT COUNT(*)
                  FROM tags
                 WHERE kind = :kind
                   AND (f_unaccent(lower(trim(name))) = f_unaccent(lower(trim(:name))) OR slug = :slug)
                   AND id <> :excludeId
                """, params, Integer.class);
        return count != null && count > 0;
    }

    public boolean existsApprovedIngredientDuplicate(String name, long excludeId) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("name", name.trim())
                .addValue("excludeId", excludeId);
        Integer count = jdbc.queryForObject("""
                SELECT COUNT(*)
                  FROM ingredients
                 WHERE status = 'APPROVED'
                   AND name_normalized = f_unaccent(lower(trim(:name)))
                   AND id <> :excludeId
                """, params, Integer.class);
        return count != null && count > 0;
    }

    public boolean aisleCategoryExists(long aisleCategoryId) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM aisle_categories WHERE id = :id",
                new MapSqlParameterSource("id", aisleCategoryId),
                Integer.class);
        return count != null && count > 0;
    }

    public boolean allAllergensExist(Set<Long> allergenIds) {
        if (allergenIds == null || allergenIds.isEmpty()) {
            return true;
        }
        Integer found = jdbc.queryForObject(
                "SELECT COUNT(*) FROM allergens WHERE id IN (:ids)",
                new MapSqlParameterSource("ids", allergenIds),
                Integer.class);
        return found != null && found == allergenIds.size();
    }

    public long insertCategoryOrCuisine(
            TaxonomyKind kind, String name, String slug, int position, boolean active) {
        String table = kind == TaxonomyKind.CATEGORY ? "categories" : "cuisines";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("name", name.trim())
                .addValue("slug", slug)
                .addValue("position", position)
                .addValue("active", active);
        Long id = jdbc.queryForObject(
                "INSERT INTO " + table + " (name, slug, position, is_active) "
                        + "VALUES (:name, :slug, :position, :active) RETURNING id",
                params,
                Long.class);
        return id != null ? id : 0L;
    }

    public void updateCategoryOrCuisine(
            TaxonomyKind kind, long id, String name, String slug, int position, boolean active) {
        String table = kind == TaxonomyKind.CATEGORY ? "categories" : "cuisines";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("name", name.trim())
                .addValue("slug", slug)
                .addValue("position", position)
                .addValue("active", active);
        jdbc.update(
                "UPDATE " + table + " SET name = :name, slug = :slug, position = :position, "
                        + "is_active = :active, updated_at = now() WHERE id = :id",
                params);
    }

    public long insertTag(String name, String slug, String subKind, int position, boolean active) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("name", name.trim())
                .addValue("slug", slug)
                .addValue("kind", subKind)
                .addValue("position", position)
                .addValue("active", active);
        Long id = jdbc.queryForObject("""
                INSERT INTO tags (kind, name, slug, position, is_active)
                VALUES (:kind, :name, :slug, :position, :active)
                RETURNING id
                """, params, Long.class);
        return id != null ? id : 0L;
    }

    public void updateTag(long id, String name, String slug, String subKind, int position, boolean active) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("name", name.trim())
                .addValue("slug", slug)
                .addValue("kind", subKind)
                .addValue("position", position)
                .addValue("active", active);
        jdbc.update("""
                UPDATE tags
                   SET kind = :kind,
                       name = :name,
                       slug = :slug,
                       position = :position,
                       is_active = :active,
                       updated_at = now()
                 WHERE id = :id
                """, params);
    }

    public long insertIngredient(
            String name, String subKind, Long aisleCategoryId, Set<Long> allergenIds, boolean active) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("name", name.trim())
                .addValue("kind", subKind)
                .addValue("aisleCategoryId", aisleCategoryId)
                .addValue("active", active);
        Long id = jdbc.queryForObject("""
                INSERT INTO ingredients (name, name_normalized, kind, status, aisle_category_id, is_active)
                VALUES (trim(:name), f_unaccent(lower(trim(:name))), :kind, 'APPROVED', :aisleCategoryId, :active)
                RETURNING id
                """, params, Long.class);
        long ingId = id != null ? id : 0L;
        replaceIngredientAllergens(ingId, allergenIds);
        return ingId;
    }

    public void updateIngredient(
            long id, String name, String subKind, Long aisleCategoryId, Set<Long> allergenIds, boolean active) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("name", name.trim())
                .addValue("kind", subKind)
                .addValue("aisleCategoryId", aisleCategoryId)
                .addValue("active", active);
        jdbc.update("""
                UPDATE ingredients
                   SET name = trim(:name),
                       name_normalized = f_unaccent(lower(trim(:name))),
                       kind = :kind,
                       aisle_category_id = :aisleCategoryId,
                       is_active = :active,
                       updated_at = now()
                 WHERE id = :id
                   AND status = 'APPROVED'
                """, params);
        replaceIngredientAllergens(id, allergenIds);
    }

    public void updateStatus(TaxonomyKind taxonomyKind, long id, boolean active) {
        String table = switch (taxonomyKind) {
            case CATEGORY -> "categories";
            case CUISINE -> "cuisines";
            case TAG -> "tags";
            case INGREDIENT -> "ingredients";
        };
        jdbc.update(
                "UPDATE " + table + " SET is_active = :active, updated_at = now() WHERE id = :id",
                new MapSqlParameterSource().addValue("id", id).addValue("active", active));
    }

    public ReferenceSummary countReferences(TaxonomyKind taxonomyKind, long id) {
        MapSqlParameterSource params = new MapSqlParameterSource("id", id);
        return switch (taxonomyKind) {
            case CATEGORY -> {
                Long recipes = jdbc.queryForObject(
                        "SELECT COUNT(*) FROM recipes WHERE category_id = :id", params, Long.class);
                long r = recipes != null ? recipes : 0L;
                yield new ReferenceSummary(r, r);
            }
            case CUISINE -> {
                Long recipes = jdbc.queryForObject(
                        "SELECT COUNT(*) FROM recipes WHERE cuisine_id = :id", params, Long.class);
                Long prefs = jdbc.queryForObject(
                        "SELECT COUNT(*) FROM user_preferred_cuisines WHERE cuisine_id = :id", params, Long.class);
                long r = recipes != null ? recipes : 0L;
                long p = prefs != null ? prefs : 0L;
                yield new ReferenceSummary(r, r + p);
            }
            case TAG -> {
                Long recipes = jdbc.queryForObject(
                        "SELECT COUNT(*) FROM recipe_tags WHERE tag_id = :id", params, Long.class);
                long r = recipes != null ? recipes : 0L;
                yield new ReferenceSummary(r, r);
            }
            case INGREDIENT -> {
                Long recipes = jdbc.queryForObject(
                        "SELECT COUNT(DISTINCT recipe_id) FROM recipe_ingredients WHERE ingredient_id = :id",
                        params, Long.class);
                Long excluded = jdbc.queryForObject(
                        "SELECT COUNT(*) FROM user_excluded_ingredients WHERE ingredient_id = :id",
                        params, Long.class);
                Long shopping = jdbc.queryForObject(
                        "SELECT COUNT(*) FROM shopping_list_items WHERE ingredient_id = :id",
                        params, Long.class);
                long r = recipes != null ? recipes : 0L;
                long total = r + (excluded != null ? excluded : 0L) + (shopping != null ? shopping : 0L);
                yield new ReferenceSummary(r, total);
            }
        };
    }

    public void hardDelete(TaxonomyKind taxonomyKind, long id) {
        String table = switch (taxonomyKind) {
            case CATEGORY -> "categories";
            case CUISINE -> "cuisines";
            case TAG -> "tags";
            case INGREDIENT -> "ingredients";
        };
        jdbc.update("DELETE FROM " + table + " WHERE id = :id", new MapSqlParameterSource("id", id));
    }

    public List<Long> findPublishedRecipeIdsForTag(long tagId) {
        return jdbc.queryForList("""
                SELECT DISTINCT r.id
                  FROM recipes r
                  JOIN recipe_tags rt ON rt.recipe_id = r.id
                 WHERE rt.tag_id = :id
                   AND r.status = 'PUBLISHED'
                 ORDER BY r.id ASC
                """, new MapSqlParameterSource("id", tagId), Long.class);
    }

    public List<Long> findPublishedRecipeIdsForIngredient(long ingredientId) {
        return jdbc.queryForList("""
                SELECT DISTINCT r.id
                  FROM recipes r
                  JOIN recipe_ingredients ri ON ri.recipe_id = r.id
                 WHERE ri.ingredient_id = :id
                   AND r.status = 'PUBLISHED'
                 ORDER BY r.id ASC
                """, new MapSqlParameterSource("id", ingredientId), Long.class);
    }

    private void replaceIngredientAllergens(long ingredientId, Set<Long> allergenIds) {
        jdbc.update(
                "DELETE FROM ingredient_allergens WHERE ingredient_id = :id",
                new MapSqlParameterSource("id", ingredientId));
        if (allergenIds != null && !allergenIds.isEmpty()) {
            for (Long allergenId : allergenIds) {
                jdbc.update("""
                        INSERT INTO ingredient_allergens (ingredient_id, allergen_id)
                        VALUES (:ingId, :allergenId)
                        ON CONFLICT (ingredient_id, allergen_id) DO NOTHING
                        """, new MapSqlParameterSource()
                        .addValue("ingId", ingredientId)
                        .addValue("allergenId", allergenId));
            }
        }
    }

    private List<TaxonomyItemDto> queryCategoryOrCuisine(
            String table, String recipeFkColumn, TaxonomyKind kind, MapSqlParameterSource params) {
        String sql = "SELECT t.id, t.name, t.slug, t.is_active, t.position, t.updated_at, "
                + "(SELECT COUNT(*) FROM recipes r WHERE r." + recipeFkColumn + " = t.id AND r.status = 'PUBLISHED') AS pub_count, "
                + "(SELECT COUNT(*) FROM recipes r WHERE r." + recipeFkColumn + " = t.id) AS total_count "
                + "FROM " + table + " t "
                + "WHERE (:active IS NULL OR t.is_active = :active) "
                + "AND (:query IS NULL OR f_unaccent(lower(t.name)) LIKE '%' || f_unaccent(lower(:query)) || '%' ESCAPE '\\') "
                + "ORDER BY t.position ASC, t.name ASC, t.id ASC "
                + "LIMIT :limit OFFSET :offset";

        return jdbc.query(sql, params, (rs, i) -> {
            Timestamp ts = rs.getTimestamp("updated_at");
            return new TaxonomyItemDto(
                    rs.getLong("id"),
                    kind,
                    rs.getString("name"),
                    rs.getString("slug"),
                    null,
                    null,
                    null,
                    List.of(),
                    rs.getLong("pub_count"),
                    rs.getLong("total_count"),
                    rs.getBoolean("is_active"),
                    rs.getInt("position"),
                    ts != null ? ts.toInstant() : Instant.now());
        });
    }

    private Optional<TaxonomyItemDto> findCategoryOrCuisineById(
            String table, String recipeFkColumn, TaxonomyKind kind, MapSqlParameterSource params) {
        String sql = "SELECT t.id, t.name, t.slug, t.is_active, t.position, t.updated_at, "
                + "(SELECT COUNT(*) FROM recipes r WHERE r." + recipeFkColumn + " = t.id AND r.status = 'PUBLISHED') AS pub_count, "
                + "(SELECT COUNT(*) FROM recipes r WHERE r." + recipeFkColumn + " = t.id) AS total_count "
                + "FROM " + table + " t WHERE t.id = :id";

        return jdbc.query(sql, params, (rs, i) -> {
            Timestamp ts = rs.getTimestamp("updated_at");
            return new TaxonomyItemDto(
                    rs.getLong("id"),
                    kind,
                    rs.getString("name"),
                    rs.getString("slug"),
                    null,
                    null,
                    null,
                    List.of(),
                    rs.getLong("pub_count"),
                    rs.getLong("total_count"),
                    rs.getBoolean("is_active"),
                    rs.getInt("position"),
                    ts != null ? ts.toInstant() : Instant.now());
        }).stream().findFirst();
    }

    private List<TaxonomyItemDto> queryTags(MapSqlParameterSource params) {
        return jdbc.query("""
                SELECT t.id,
                       t.name,
                       t.slug,
                       t.kind,
                       t.is_active,
                       t.position,
                       t.updated_at,
                       (SELECT COUNT(*) FROM recipe_tags rt
                          JOIN recipes r ON r.id = rt.recipe_id
                         WHERE rt.tag_id = t.id AND r.status = 'PUBLISHED') AS pub_count,
                       (SELECT COUNT(*) FROM recipe_tags rt
                         WHERE rt.tag_id = t.id) AS total_count
                  FROM tags t
                 WHERE (:active IS NULL OR t.is_active = :active)
                   AND (:subKind IS NULL OR t.kind = :subKind)
                   AND (:query IS NULL OR f_unaccent(lower(t.name)) LIKE '%' || f_unaccent(lower(:query)) || '%' ESCAPE '\\')
                 ORDER BY t.kind ASC, t.position ASC, t.name ASC, t.id ASC
                 LIMIT :limit OFFSET :offset
                """, params, (rs, i) -> {
            Timestamp ts = rs.getTimestamp("updated_at");
            return new TaxonomyItemDto(
                    rs.getLong("id"),
                    TaxonomyKind.TAG,
                    rs.getString("name"),
                    rs.getString("slug"),
                    rs.getString("kind"),
                    null,
                    null,
                    List.of(),
                    rs.getLong("pub_count"),
                    rs.getLong("total_count"),
                    rs.getBoolean("is_active"),
                    rs.getInt("position"),
                    ts != null ? ts.toInstant() : Instant.now());
        });
    }

    private Optional<TaxonomyItemDto> findTagById(MapSqlParameterSource params) {
        return jdbc.query("""
                SELECT t.id,
                       t.name,
                       t.slug,
                       t.kind,
                       t.is_active,
                       t.position,
                       t.updated_at,
                       (SELECT COUNT(*) FROM recipe_tags rt
                          JOIN recipes r ON r.id = rt.recipe_id
                         WHERE rt.tag_id = t.id AND r.status = 'PUBLISHED') AS pub_count,
                       (SELECT COUNT(*) FROM recipe_tags rt
                         WHERE rt.tag_id = t.id) AS total_count
                  FROM tags t
                 WHERE t.id = :id
                """, params, (rs, i) -> {
            Timestamp ts = rs.getTimestamp("updated_at");
            return new TaxonomyItemDto(
                    rs.getLong("id"),
                    TaxonomyKind.TAG,
                    rs.getString("name"),
                    rs.getString("slug"),
                    rs.getString("kind"),
                    null,
                    null,
                    List.of(),
                    rs.getLong("pub_count"),
                    rs.getLong("total_count"),
                    rs.getBoolean("is_active"),
                    rs.getInt("position"),
                    ts != null ? ts.toInstant() : Instant.now());
        }).stream().findFirst();
    }

    private List<TaxonomyItemDto> queryIngredients(MapSqlParameterSource params) {
        List<IngredientBaseRow> rows = jdbc.query("""
                SELECT i.id,
                       i.name,
                       i.kind,
                       i.aisle_category_id,
                       ac.name_vi AS aisle_name,
                       i.is_active,
                       i.updated_at,
                       (SELECT COUNT(DISTINCT r.id)
                          FROM recipe_ingredients ri
                          JOIN recipes r ON r.id = ri.recipe_id
                         WHERE ri.ingredient_id = i.id AND r.status = 'PUBLISHED') AS pub_count,
                       (SELECT COUNT(DISTINCT ri.recipe_id)
                          FROM recipe_ingredients ri
                         WHERE ri.ingredient_id = i.id) AS total_count
                  FROM ingredients i
                  LEFT JOIN aisle_categories ac ON ac.id = i.aisle_category_id
                 WHERE i.status = 'APPROVED'
                   AND (:active IS NULL OR i.is_active = :active)
                   AND (:subKind IS NULL OR i.kind = :subKind)
                   AND (:query IS NULL OR i.name_normalized LIKE '%' || f_unaccent(lower(:query)) || '%' ESCAPE '\\')
                 ORDER BY i.name ASC, i.id ASC
                 LIMIT :limit OFFSET :offset
                """, params, (rs, i) -> {
            Timestamp ts = rs.getTimestamp("updated_at");
            return new IngredientBaseRow(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("kind"),
                    (Long) rs.getObject("aisle_category_id"),
                    rs.getString("aisle_name"),
                    rs.getLong("pub_count"),
                    rs.getLong("total_count"),
                    rs.getBoolean("is_active"),
                    ts != null ? ts.toInstant() : Instant.now());
        });

        if (rows.isEmpty()) {
            return List.of();
        }
        List<Long> ids = rows.stream().map(IngredientBaseRow::id).toList();
        Map<Long, List<AllergenChipDto>> allergensByIngredient = new LinkedHashMap<>();
        jdbc.query("""
                SELECT ia.ingredient_id, al.id, al.code, al.name_vi
                  FROM ingredient_allergens ia
                  JOIN allergens al ON al.id = ia.allergen_id
                 WHERE ia.ingredient_id IN (:ids)
                 ORDER BY al.id ASC
                """, new MapSqlParameterSource("ids", ids), rs -> {
            long ingId = rs.getLong("ingredient_id");
            allergensByIngredient.computeIfAbsent(ingId, k -> new ArrayList<>())
                    .add(new AllergenChipDto(rs.getLong("id"), rs.getString("code"), rs.getString("name_vi")));
        });

        return rows.stream()
                .map(r -> new TaxonomyItemDto(
                        r.id(),
                        TaxonomyKind.INGREDIENT,
                        r.name(),
                        null,
                        r.kind(),
                        r.aisleCategoryId(),
                        r.aisleName(),
                        allergensByIngredient.getOrDefault(r.id(), List.of()),
                        r.pubCount(),
                        r.totalCount(),
                        r.active(),
                        0,
                        r.updatedAt()))
                .toList();
    }

    private Optional<TaxonomyItemDto> findApprovedIngredientById(MapSqlParameterSource params) {
        List<AllergenChipDto> allergens = jdbc.query("""
                SELECT al.id, al.code, al.name_vi
                  FROM ingredient_allergens ia
                  JOIN allergens al ON al.id = ia.allergen_id
                 WHERE ia.ingredient_id = :id
                 ORDER BY al.id ASC
                """, params, (rs, i) -> new AllergenChipDto(
                rs.getLong("id"), rs.getString("code"), rs.getString("name_vi")));

        return jdbc.query("""
                SELECT i.id,
                       i.name,
                       i.kind,
                       i.aisle_category_id,
                       ac.name_vi AS aisle_name,
                       i.is_active,
                       i.updated_at,
                       (SELECT COUNT(DISTINCT r.id)
                          FROM recipe_ingredients ri
                          JOIN recipes r ON r.id = ri.recipe_id
                         WHERE ri.ingredient_id = i.id AND r.status = 'PUBLISHED') AS pub_count,
                       (SELECT COUNT(DISTINCT ri.recipe_id)
                          FROM recipe_ingredients ri
                         WHERE ri.ingredient_id = i.id) AS total_count
                  FROM ingredients i
                  LEFT JOIN aisle_categories ac ON ac.id = i.aisle_category_id
                 WHERE i.id = :id
                   AND i.status = 'APPROVED'
                """, params, (rs, i) -> {
            Timestamp ts = rs.getTimestamp("updated_at");
            return new TaxonomyItemDto(
                    rs.getLong("id"),
                    TaxonomyKind.INGREDIENT,
                    rs.getString("name"),
                    null,
                    rs.getString("kind"),
                    (Long) rs.getObject("aisle_category_id"),
                    rs.getString("aisle_name"),
                    allergens,
                    rs.getLong("pub_count"),
                    rs.getLong("total_count"),
                    rs.getBoolean("is_active"),
                    0,
                    ts != null ? ts.toInstant() : Instant.now());
        }).stream().findFirst();
    }

    private static MapSqlParameterSource filterParams(String query, Boolean active, String subKind) {
        String escapedQuery = (query == null || query.isBlank()) ? null : escapeLike(query.trim());
        String cleanSubKind = (subKind == null || subKind.isBlank()) ? null : subKind.trim().toUpperCase();
        return new MapSqlParameterSource()
                .addValue("query", escapedQuery, Types.VARCHAR)
                .addValue("active", active, Types.BOOLEAN)
                .addValue("subKind", cleanSubKind, Types.VARCHAR);
    }

    private static String escapeLike(String raw) {
        return raw.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    public record ReferenceSummary(long recipeReferenceCount, long totalReferenceCount) {
    }

    private record IngredientBaseRow(
            long id,
            String name,
            String kind,
            Long aisleCategoryId,
            String aisleName,
            long pubCount,
            long totalCount,
            boolean active,
            Instant updatedAt) {
    }
}
