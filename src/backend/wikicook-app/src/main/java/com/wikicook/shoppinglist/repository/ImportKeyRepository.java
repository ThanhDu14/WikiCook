package com.wikicook.shoppinglist.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * The Idempotency-Key ledger of the shopping-list imports (V505), scoped to the caller and the operation. It joins
 * the import's transaction: a claim that is rolled back frees the key for the next attempt.
 */
@Repository
public class ImportKeyRepository {

    /** Which import a key belongs to; the same UUID sent to both endpoints is two different requests. */
    public enum Operation { RECIPE, MEAL_PLAN }

    private final NamedParameterJdbcTemplate jdbc;

    public ImportKeyRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Claims the key for this import. A concurrent request with the same key waits on the primary key until the first
     * one commits (then it gets false) or rolls back (then it gets the claim).
     *
     * @return true when this request is the first with the key and must import; false for a replay
     */
    public boolean claim(Long userId, Operation operation, UUID key) {
        Map<String, Object> params = Map.of("user", userId, "op", operation.name(), "key", key);
        jdbc.update("""
                DELETE FROM shopping_list_import_keys
                 WHERE user_id = :user AND created_at < now() - INTERVAL '1 day'
                """, params);
        return jdbc.update("""
                INSERT INTO shopping_list_import_keys (user_id, operation, idempotency_key)
                VALUES (:user, :op, :key)
                ON CONFLICT DO NOTHING
                """, params) == 1;
    }

    /** Records which list the import filled, so a replay can answer with it. */
    public void complete(Long userId, Operation operation, UUID key, Long shoppingListId) {
        jdbc.update("""
                UPDATE shopping_list_import_keys SET shopping_list_id = :list
                 WHERE user_id = :user AND operation = :op AND idempotency_key = :key
                """, Map.of("user", userId, "op", operation.name(), "key", key, "list", shoppingListId));
    }

    /** The list the first request with this key filled. */
    public Optional<Long> findListId(Long userId, Operation operation, UUID key) {
        List<Long> ids = jdbc.queryForList("""
                SELECT shopping_list_id FROM shopping_list_import_keys
                 WHERE user_id = :user AND operation = :op AND idempotency_key = :key
                """, Map.of("user", userId, "op", operation.name(), "key", key), Long.class);
        return ids.stream().filter(java.util.Objects::nonNull).findFirst();
    }
}
