package com.wikicook.review.service;

import com.wikicook.common.media.CooksnapKeys;
import com.wikicook.common.media.MediaStorage;
import com.wikicook.review.repository.CooksnapFilesPendingRepository;
import com.wikicook.review.repository.CooksnapFilesPendingRepository.Move;
import com.wikicook.review.repository.CooksnapFilesPendingRepository.Pending;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Cooksnap files in the shared {@link MediaStorage} (local disk or S3, {@code wikicook.media.storage}), under the keys
 * of {@link CooksnapKeys}. Writes are undone when the transaction rolls back; deletions and hiding happen after it
 * commits, so the database and the files never disagree about a committed Cooksnap.
 *
 * <p>A hide or restore is first recorded in {@code cooksnaps.files_pending}, inside the transaction that changes the
 * status. The move after commit clears it; when the media store fails (an S3 outage, say) the mark stays and
 * {@link #retryPending(int)}, run by {@code CooksnapFileSyncJob}, moves the files later. A hidden photo therefore never
 * stays on the public path for good (070 FR-008, UC-070-02 §8).
 */
@Service
public class MediaStorageCooksnapService implements StorageService {

    private static final Logger log = LoggerFactory.getLogger(MediaStorageCooksnapService.class);

    private final MediaStorage storage;
    private final CooksnapFilesPendingRepository pending;

    public MediaStorageCooksnapService(MediaStorage storage, CooksnapFilesPendingRepository pending) {
        this.storage = storage;
        this.pending = pending;
    }

    @Override
    public void store(String storageKey, byte[] fullImageBytes, byte[] thumbnailBytes) {
        storage.store(CooksnapKeys.publicKey(storageKey, false), fullImageBytes);
        // The CDN serves the thumbnail key as it is, so there is always one: the full image when none was made
        byte[] thumbnail = thumbnailBytes != null && thumbnailBytes.length > 0 ? thumbnailBytes : fullImageBytes;
        storage.store(CooksnapKeys.publicKey(storageKey, true), thumbnail);

        registerRollbackDeletion(storageKey);
    }

    @Override
    public Resource loadAsResource(String storageKey, boolean thumbnail) {
        Optional<Resource> resource = storage.load(CooksnapKeys.publicKey(storageKey, thumbnail));
        if (resource.isEmpty() && thumbnail) {
            resource = storage.load(CooksnapKeys.publicKey(storageKey, false));
        }
        return resource.orElse(null);
    }

    @Override
    public void delete(String storageKey) {
        deleteFiles(storageKey);
    }

    @Override
    public void registerRollbackDeletion(String storageKey) {
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status == STATUS_ROLLED_BACK) {
                        log.info("Transaction rolled back: deleting files for storageKey {}", storageKey);
                        deleteFiles(storageKey);
                    }
                }
            });
        }
    }

    @Override
    public void registerPostCommitDeletion(String storageKey) {
        afterCommit(storageKey, "deleting removed files", () -> deleteFiles(storageKey));
    }

    @Override
    public void registerPostCommitHide(String storageKey) {
        pending.mark(storageKey, Move.HIDE);
        afterCommit(storageKey, "moving hidden files off the public paths", () -> sync(storageKey, Move.HIDE));
    }

    @Override
    public void registerPostCommitRestore(String storageKey) {
        pending.mark(storageKey, Move.RESTORE);
        afterCommit(storageKey, "moving restored files back to the public paths", () -> sync(storageKey, Move.RESTORE));
    }

    /**
     * Moves the files of every Cooksnap still marked in {@code files_pending}, oldest first, at most {@code limit}.
     *
     * @return how many were moved and cleared
     */
    public int retryPending(int limit) {
        int done = 0;
        for (Pending p : pending.findPending(limit)) {
            if (sync(p.storageKey(), p.move())) {
                done++;
            }
        }
        return done;
    }

    /**
     * Moves the files and clears the mark, only while {@code move} is still the pending one (see
     * {@link CooksnapFilesPendingRepository#moveIfPending}); on failure the mark stays for the next retry.
     */
    private boolean sync(String storageKey, Move move) {
        try {
            return pending.moveIfPending(storageKey, move, () -> moveFiles(storageKey, move == Move.HIDE));
        } catch (RuntimeException e) {
            log.warn("Failed to {} the files of storageKey {}, will retry: {}", move == Move.HIDE ? "hide" : "restore",
                    storageKey, e.getMessage());
            return false;
        }
    }

    private void afterCommit(String storageKey, String what, Runnable action) {
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    log.info("Transaction committed: {} for storageKey {}", what, storageKey);
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }

    /**
     * Moves the photo and its thumbnail; both are tried even when one fails, then the first failure is thrown. A move
     * is a no-op once its source is gone, so a retry after a half-done move is safe.
     */
    private void moveFiles(String storageKey, boolean hide) {
        RuntimeException failure = null;
        for (boolean thumbnail : new boolean[] {false, true}) {
            String publicKey = CooksnapKeys.publicKey(storageKey, thumbnail);
            String hiddenKey = CooksnapKeys.hiddenKey(storageKey, thumbnail);
            try {
                if (hide) {
                    storage.move(publicKey, hiddenKey);
                } else {
                    storage.move(hiddenKey, publicKey);
                }
            } catch (RuntimeException e) {
                if (failure == null) {
                    failure = e;
                } else {
                    failure.addSuppressed(e);
                }
            }
        }
        if (failure != null) {
            throw failure;
        }
    }

    private void deleteFiles(String storageKey) {
        for (boolean thumbnail : new boolean[] {false, true}) {
            for (String key : new String[] {CooksnapKeys.publicKey(storageKey, thumbnail),
                    CooksnapKeys.hiddenKey(storageKey, thumbnail)}) {
                try {
                    storage.delete(key);
                } catch (RuntimeException e) {
                    log.warn("Failed to delete {} for storageKey {}: {}", key, storageKey, e.getMessage());
                }
            }
        }
    }
}
