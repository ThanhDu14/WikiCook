package com.wikicook.review.repository;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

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
    private final TransactionTemplate ownTransaction;

    public CooksnapFilesPendingRepository(NamedParameterJdbcTemplate jdbc, PlatformTransactionManager transactions) {
        this.jdbc = jdbc;
        this.ownTransaction = new TransactionTemplate(transactions);
        // its own transaction even when called from afterCommit of the moderation transaction
        this.ownTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    /** Records that the files must move; a later hide or restore of the same Cooksnap replaces the earlier one. */
    public void mark(String storageKey, Move move) {
        jdbc.update("UPDATE cooksnaps SET files_pending = :move WHERE storage_key = :key",
                Map.of("move", move.name(), "key", storageKey));
    }

    /**
     * Runs {@code mover} only while {@code move} is still the pending move of the Cooksnap, then clears the mark, under
     * a lock on its row. A hide or restore marks the same row, so it waits for a move in progress, and a stale move (a
     * retry that read HIDE before a newer RESTORE was recorded or already done) finds a different mark and does
     * nothing: the files always end where the newest decision put them. When {@code mover} throws, the mark stays.
     *
     * @return whether the files were moved and the mark cleared
     */
    public boolean moveIfPending(String storageKey, Move move, Runnable mover) {
        return Boolean.TRUE.equals(ownTransaction.execute(tx -> {
            List<String> current = jdbc.queryForList(
                    "SELECT files_pending FROM cooksnaps WHERE storage_key = :key FOR UPDATE",
                    Map.of("key", storageKey), String.class);
            if (current.size() != 1 || !move.name().equals(current.get(0))) {
                return false;
            }
            mover.run();
            clear(storageKey, move);
            return true;
        }));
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
