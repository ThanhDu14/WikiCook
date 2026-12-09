package com.wikicook.review.repository;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * The {@code cooksnaps.files_pending} ledger (V504): a hide or restore whose file move has not been done yet. It is
 * written in the transaction that changes the status, so a move that fails after commit is never lost.
 */
@Repository
public class CooksnapFilesPendingRepository {

    /** Which way the files of a Cooksnap still have to move. */
    public enum Move { HIDE, RESTORE }

    public record Pending(String storageKey, Move move) {
    }

    private final NamedParameterJdbcTemplate jdbc;

    public CooksnapFilesPendingRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Records that the files must move; a later hide or restore of the same Cooksnap replaces the earlier one. */
    public void mark(String storageKey, Move move) {
        jdbc.update("UPDATE cooksnaps SET files_pending = :move WHERE storage_key = :key",
                Map.of("move", move.name(), "key", storageKey));
    }

    /** Clears the mark once the files moved, unless the Cooksnap was flipped the other way in the meantime. */
    public void clear(String storageKey, Move move) {
        jdbc.update("UPDATE cooksnaps SET files_pending = NULL WHERE storage_key = :key AND files_pending = :move",
                Map.of("move", move.name(), "key", storageKey));
    }

    /** The oldest moves still to do, at most {@code limit}. */
    public List<Pending> findPending(int limit) {
        return jdbc.query("""
                SELECT storage_key, files_pending FROM cooksnaps
                 WHERE files_pending IS NOT NULL
                 ORDER BY id
                 LIMIT :limit
                """, Map.of("limit", limit),
                (rs, n) -> new Pending(rs.getString("storage_key"), Move.valueOf(rs.getString("files_pending"))));
    }
}
