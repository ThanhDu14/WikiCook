package com.wikicook.recipe.repository;

import com.wikicook.recipe.domain.RecipeStatus;
import com.wikicook.recipe.dto.MyRecipesPageDto.MyRecipeCardDto;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/** The author's recipe cards on {@code idx_recipes_author_status} (FR-031). */
@Repository
public class MyRecipesQueryRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public MyRecipesQueryRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** {@code status = null}: every status. Newest change first; {@code lastMessage} = message of the latest row. */
    public List<MyRecipeCardDto> page(long authorId, RecipeStatus status, int limit, int offset) {
        Map<String, Object> params = new HashMap<>();
        params.put("author", authorId);
        params.put("status", status == null ? null : status.name());
        params.put("limit", limit);
        params.put("offset", offset);
        return jdbc.query("""
                SELECT r.id, r.title, r.status, r.updated_at, r.last_wizard_step,
                       (SELECT coalesce(m.external_url, '/api/v1/media/' || m.storage_key)
                          FROM recipe_media m WHERE m.recipe_id = r.id AND m.role = 'COVER') AS cover_url,
                       (SELECT h.message FROM recipe_status_history h WHERE h.recipe_id = r.id
                         ORDER BY h.created_at DESC, h.id DESC LIMIT 1) AS last_message
                FROM recipes r
                WHERE r.author_id = :author AND (CAST(:status AS VARCHAR) IS NULL OR r.status = :status)
                ORDER BY r.updated_at DESC, r.id DESC
                LIMIT :limit OFFSET :offset
                """, params, (rs, i) -> new MyRecipeCardDto(rs.getLong("id"), rs.getString("title"),
                rs.getString("cover_url"), RecipeStatus.valueOf(rs.getString("status")),
                rs.getTimestamp("updated_at").toInstant(), rs.getInt("last_wizard_step"),
                rs.getString("last_message")));
    }

    /** Every status key, 0 when the author has none. */
    public Map<RecipeStatus, Long> counts(long authorId) {
        Map<RecipeStatus, Long> counts = new EnumMap<>(RecipeStatus.class);
        for (RecipeStatus status : RecipeStatus.values()) {
            counts.put(status, 0L);
        }
        jdbc.query("SELECT status, count(*) AS n FROM recipes WHERE author_id = :author GROUP BY status",
                Map.of("author", authorId), rs -> {
                    counts.put(RecipeStatus.valueOf(rs.getString("status")), rs.getLong("n"));
                });
        return counts;
    }
}
