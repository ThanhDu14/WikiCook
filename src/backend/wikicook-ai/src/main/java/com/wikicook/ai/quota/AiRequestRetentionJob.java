package com.wikicook.ai.quota;

import java.time.Clock;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * Removes nutrition attempts older than 30 days from {@code ai_requests} (090 NFR-009, research R16): the
 * administrator's attempt history keeps at least 30 days. It only deletes log rows and never asks the AI, so it is not
 * the "nightly estimate sweep" the spec rules out. Meal planner rows stay with the embedding reconcile job of 031
 * (90 days, T085).
 */
public class AiRequestRetentionJob {

    static final Duration KEEP_NUTRITION = Duration.ofDays(30);

    private static final Logger log = LoggerFactory.getLogger(AiRequestRetentionJob.class);

    private final AiRequestRepository requests;
    private final Clock clock;

    public AiRequestRetentionJob(AiRequestRepository requests, Clock clock) {
        this.requests = requests;
        this.clock = clock;
    }

    @Scheduled(cron = "0 0 4 * * *", zone = "Asia/Ho_Chi_Minh")
    public void run() {
        try {
            purge();
        } catch (RuntimeException e) {
            log.warn("Nutrition attempt purge failed: {}", e.getClass().getSimpleName());
        }
    }

    /** @return the rows removed */
    int purge() {
        int deleted = requests.deleteOlderThan(AiFeature.NUTRITION, clock.instant().minus(KEEP_NUTRITION));
        if (deleted > 0) {
            log.info("Removed {} nutrition attempts older than {} days", deleted, KEEP_NUTRITION.toDays());
        }
        return deleted;
    }
}
