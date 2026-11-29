package com.wikicook.admin.repository;

import com.wikicook.admin.domain.TaxonomyKind;
import com.wikicook.admin.dto.AllergenChipDto;
import com.wikicook.admin.dto.IngredientProposalItemDto;
import com.wikicook.admin.dto.IngredientProposalItemDto.NearestIngredientMatchDto;
import com.wikicook.admin.dto.IngredientProposalItemDto.ReferencingRecipeDto;
import com.wikicook.admin.dto.TaxonomyItemDto;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * JDBC repository for proposed ingredient triage ({@code AD11-IngredientProposals}, {@code 060 FR-007}).
 */
@Repository
public class AdminIngredientProposalRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public AdminIngredientProposalRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<IngredientProposalItemDto> findProposedQueue(int page, int size) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("limit", size)
                .addValue("offset", (long) page * size);

        List<ProposalRow> rows = jdbc.query("""
                SELECT p.id,
                       p.name AS proposed_name,
                       p.proposed_by,
                       COALESCE(u.display_name, 'Người dùng đã xóa') AS proposer_display_name,
                       p.created_at,
                       nm.match_id,
                       nm.match_name,
                       nm.sim
                  FROM ingredients p
                  LEFT JOIN users u ON u.id = p.proposed_by
                  LEFT JOIN LATERAL (
                      SELECT a.id AS match_id,
                             a.name AS match_name,
                             ROUND(similarity(a.name_normalized, p.name_normalized)::numeric, 2)::double precision AS sim
                        FROM ingredients a
                       WHERE a.status = 'APPROVED'
                         AND a.is_active = true
                         AND similarity(a.name_normalized, p.name_normalized) >= 0.25
                       ORDER BY similarity(a.name_normalized, p.name_normalized) DESC, a.id ASC
                       LIMIT 1
                  ) nm ON true
                 WHERE p.status = 'PROPOSED'
                 ORDER BY p.created_at ASC, p.id ASC
                 LIMIT :limit OFFSET :offset
                """, params, (rs, i) -> {
            Long matchId = (Long) rs.getObject("match_id");
            NearestIngredientMatchDto nearest = matchId != null
                    ? new NearestIngredientMatchDto(matchId, rs.getString("match_name"), rs.getDouble("sim"))
                    : null;
            Timestamp ts = rs.getTimestamp("created_at");
            return new ProposalRow(
                    rs.getLong("id"),
                    rs.getString("proposed_name"),
                    nearest,
                    (Long) rs.getObject("proposed_by"),
                    rs.getString("proposer_display_name"),
                    ts != null ? ts.toInstant() : Instant.now());
        });

        if (rows.isEmpty()) {
            return List.of();
        }

        List<Long> proposalIds = rows.stream().map(ProposalRow::id).toList();
        Map<Long, List<ReferencingRecipeDto>> recipesByIngredient = new LinkedHashMap<>();
        jdbc.query("""
                SELECT DISTINCT ri.ingredient_id,
                       r.id AS recipe_id,
                       COALESCE(r.title, 'Công thức chưa đặt tên') AS title,
                       r.status
                  FROM recipe_ingredients ri
                  JOIN recipes r ON r.id = ri.recipe_id
                 WHERE ri.ingredient_id IN (:ids)
                 ORDER BY r.id ASC
                """, new MapSqlParameterSource("ids", proposalIds), rs -> {
            long ingId = rs.getLong("ingredient_id");
            recipesByIngredient.computeIfAbsent(ingId, k -> new ArrayList<>())
                    .add(new ReferencingRecipeDto(
                            rs.getLong("recipe_id"),
                            rs.getString("title"),
                            rs.getString("status")));
        });

        return rows.stream()
                .map(r -> new IngredientProposalItemDto(
                        r.id(),
                        r.proposedName(),
                        r.nearestMatch(),
                        recipesByIngredient.getOrDefault(r.id(), List.of()),
                        r.proposerId(),
                        r.proposerDisplayName(),
                        r.createdAt()))
                .toList();
    }

    public long countProposedQueue() {
        Long count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM ingredients WHERE status = 'PROPOSED'",
                new MapSqlParameterSource(),
                Long.class);
        return count != null ? count : 0L;
    }

    public Optional<IngredientRecord> findIngredientById(long id) {
        return jdbc.query("""
                SELECT id, name, status, is_active
                  FROM ingredients
                 WHERE id = :id
                """, new MapSqlParameterSource("id", id), (rs, i) -> new IngredientRecord(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("status"),
                rs.getBoolean("is_active"))).stream().findFirst();
    }

    public boolean existsApprovedNormalizedName(String candidateName, long excludeId) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("name", candidateName)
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

    public boolean allAllergensExist(List<Long> allergenIds) {
        if (allergenIds == null || allergenIds.isEmpty()) {
            return true;
        }
        Set<Long> uniqueIds = new LinkedHashSet<>(allergenIds);
        Integer found = jdbc.queryForObject(
                "SELECT COUNT(*) FROM allergens WHERE id IN (:ids)",
                new MapSqlParameterSource("ids", uniqueIds),
                Integer.class);
        return found != null && found == uniqueIds.size();
    }

    public boolean approveProposal(
            long proposalId,
            String canonicalName,
            String kind,
            Long aisleCategoryId,
            List<Long> allergenIds) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", proposalId)
                .addValue("name", canonicalName.trim())
                .addValue("kind", kind)
                .addValue("aisleCategoryId", aisleCategoryId);

        int updated = jdbc.update("""
                UPDATE ingredients
                   SET name = trim(:name),
                       name_normalized = f_unaccent(lower(trim(:name))),
                       kind = :kind,
                       aisle_category_id = :aisleCategoryId,
                       status = 'APPROVED',
                       is_active = true,
                       updated_at = now()
                 WHERE id = :id
                   AND status = 'PROPOSED'
                """, params);
        if (updated != 1) {
            return false;
        }

        jdbc.update(
                "DELETE FROM ingredient_allergens WHERE ingredient_id = :id",
                new MapSqlParameterSource("id", proposalId));

        if (allergenIds != null && !allergenIds.isEmpty()) {
            for (Long allergenId : new LinkedHashSet<>(allergenIds)) {
                if (allergenId != null) {
                    jdbc.update("""
                            INSERT INTO ingredient_allergens (ingredient_id, allergen_id)
                            VALUES (:ingId, :allergenId)
                            ON CONFLICT (ingredient_id, allergen_id) DO NOTHING
                            """, new MapSqlParameterSource()
                            .addValue("ingId", proposalId)
                            .addValue("allergenId", allergenId));
                }
            }
        }
        return true;
    }

    /**
     * Repoints all recipe, shopping-list, aisle-preference, and excluded-ingredient references from
     * {@code proposalId} to {@code targetId} and deletes the proposal row.
     */
    public boolean mergeProposalIntoTarget(long proposalId, long targetId) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("proposalId", proposalId)
                .addValue("targetId", targetId);

        List<Long> locked = jdbc.queryForList(
                "SELECT id FROM ingredients WHERE id = :proposalId AND status = 'PROPOSED' FOR UPDATE",
                params,
                Long.class);
        if (locked.isEmpty()) {
            return false;
        }

        jdbc.update("""
                UPDATE recipe_ingredients
                   SET ingredient_id = :targetId,
                       updated_at = now()
                 WHERE ingredient_id = :proposalId
                """, params);

        jdbc.update("""
                UPDATE shopping_list_items
                   SET ingredient_id = :targetId,
                       updated_at = now()
                 WHERE ingredient_id = :proposalId
                """, params);

        jdbc.update("""
                INSERT INTO user_aisle_preferences (user_id, ingredient_id, aisle_category_id, created_at, updated_at)
                SELECT user_id, :targetId, aisle_category_id, created_at, now()
                  FROM user_aisle_preferences
                 WHERE ingredient_id = :proposalId
                ON CONFLICT (user_id, ingredient_id) DO NOTHING
                """, params);
        jdbc.update("DELETE FROM user_aisle_preferences WHERE ingredient_id = :proposalId", params);

        jdbc.update("""
                INSERT INTO user_excluded_ingredients (user_id, ingredient_id, created_at)
                SELECT user_id, :targetId, created_at
                  FROM user_excluded_ingredients
                 WHERE ingredient_id = :proposalId
                ON CONFLICT (user_id, ingredient_id) DO NOTHING
                """, params);
        jdbc.update("DELETE FROM user_excluded_ingredients WHERE ingredient_id = :proposalId", params);

        int deleted = jdbc.update(
                "DELETE FROM ingredients WHERE id = :proposalId AND status = 'PROPOSED'", params);
        return deleted == 1;
    }

    /**
     * Marks proposal {@code REJECTED} ({@code is_active = false}) and transitions referencing {@code PENDING}
     * recipes to {@code REVISION_REQUESTED} with {@code recipe_status_history.message}. Returns {@code null} if
     * the proposal was no longer in {@code PROPOSED} status.
     */
    public List<Long> rejectProposalAndReturnAffectedPendingRecipes(
            long proposalId, long actorId, String historyMessage) {
        int updated = jdbc.update("""
                UPDATE ingredients
                   SET status = 'REJECTED',
                       is_active = false,
                       updated_at = now()
                 WHERE id = :id
                   AND status = 'PROPOSED'
                """, new MapSqlParameterSource("id", proposalId));
        if (updated != 1) {
            return null;
        }

        List<Long> pendingRecipeIds = jdbc.queryForList("""
                SELECT DISTINCT r.id
                  FROM recipes r
                  JOIN recipe_ingredients ri ON ri.recipe_id = r.id
                 WHERE ri.ingredient_id = :ingId
                   AND r.status = 'PENDING'
                 ORDER BY r.id ASC
                """, new MapSqlParameterSource("ingId", proposalId), Long.class);

        for (Long recipeId : pendingRecipeIds) {
            int moved = jdbc.update("""
                    UPDATE recipes
                       SET status = 'REVISION_REQUESTED',
                           version = version + 1,
                           updated_at = now()
                     WHERE id = :recipeId
                       AND status = 'PENDING'
                    """, new MapSqlParameterSource("recipeId", recipeId));
            if (moved == 1) {
                jdbc.update("""
                        INSERT INTO recipe_status_history (recipe_id, revision_id, from_status, to_status, actor_id, message)
                        VALUES (:recipeId, NULL, 'PENDING', 'REVISION_REQUESTED', :actorId, :message)
                        """, new MapSqlParameterSource()
                        .addValue("recipeId", recipeId)
                        .addValue("actorId", actorId)
                        .addValue("message", historyMessage));
            }
        }
        return pendingRecipeIds;
    }

    public List<Long> findPublishedRecipeIdsUsingIngredient(long ingredientId) {
        return jdbc.queryForList("""
                SELECT DISTINCT r.id
                  FROM recipes r
                  JOIN recipe_ingredients ri ON ri.recipe_id = r.id
                 WHERE ri.ingredient_id = :ingId
                   AND r.status = 'PUBLISHED'
                 ORDER BY r.id ASC
                """, new MapSqlParameterSource("ingId", ingredientId), Long.class);
    }

    public List<Long> findAllRecipeIdsUsingIngredient(long ingredientId) {
        return jdbc.queryForList("""
                SELECT DISTINCT recipe_id
                  FROM recipe_ingredients
                 WHERE ingredient_id = :ingId
                 ORDER BY recipe_id ASC
                """, new MapSqlParameterSource("ingId", ingredientId), Long.class);
    }

    public Optional<TaxonomyItemDto> findIngredientTaxonomyItem(long ingredientId) {
        MapSqlParameterSource params = new MapSqlParameterSource("id", ingredientId);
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
                         WHERE ri.ingredient_id = i.id AND r.status = 'PUBLISHED') AS published_count,
                       (SELECT COUNT(DISTINCT ri.recipe_id)
                          FROM recipe_ingredients ri
                         WHERE ri.ingredient_id = i.id) AS total_ref_count
                  FROM ingredients i
                  LEFT JOIN aisle_categories ac ON ac.id = i.aisle_category_id
                 WHERE i.id = :id
                """, params, (rs, rowNum) -> {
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
                    rs.getLong("published_count"),
                    rs.getLong("total_ref_count"),
                    rs.getBoolean("is_active"),
                    0,
                    ts != null ? ts.toInstant() : Instant.now());
        }).stream().findFirst();
    }

    public record IngredientRecord(long id, String name, String status, boolean active) {
    }

    private record ProposalRow(
            long id,
            String proposedName,
            NearestIngredientMatchDto nearestMatch,
            Long proposerId,
            String proposerDisplayName,
            Instant createdAt) {
    }
}
