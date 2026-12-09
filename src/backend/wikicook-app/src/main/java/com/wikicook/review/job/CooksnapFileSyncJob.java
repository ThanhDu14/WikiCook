package com.wikicook.review.job;

import com.wikicook.review.service.MediaStorageCooksnapService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Retries the Cooksnap file moves that failed after commit (070 FR-008): every five minutes it moves the files of the
 * Cooksnaps still marked in {@code cooksnaps.files_pending}, so a photo hidden during an S3 outage leaves the public
 * path once the store is back. Runs only when {@code wikicook.review.jobs.enabled} is true (tests call
 * {@link #run()} directly).
 */
@Component
public class CooksnapFileSyncJob {

    private static final Logger log = LoggerFactory.getLogger(CooksnapFileSyncJob.class);
    private static final int BATCH_SIZE = 100;

    private final MediaStorageCooksnapService storage;
    private final boolean enabled;

    public CooksnapFileSyncJob(MediaStorageCooksnapService storage,
            @Value("${wikicook.review.jobs.enabled:true}") boolean enabled) {
        this.storage = storage;
        this.enabled = enabled;
    }

    @Scheduled(cron = "0 */5 * * * *", zone = "Asia/Ho_Chi_Minh")
    public void scheduled() {
        if (enabled) {
            run();
        }
    }

    /** @return how many Cooksnaps had their files moved in this run */
    public int run() {
        int moved = storage.retryPending(BATCH_SIZE);
        if (moved > 0) {
            log.info("Moved the files of {} Cooksnap(s) whose hide or restore had failed", moved);
        }
        return moved;
    }
}
