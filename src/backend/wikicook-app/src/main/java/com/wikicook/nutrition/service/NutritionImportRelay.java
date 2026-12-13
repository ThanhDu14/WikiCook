package com.wikicook.nutrition.service;

import com.wikicook.common.event.RecipesImportedEvent;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/** Bridges committed psql imports to the same AFTER_COMMIT listener as in-process imports. */
@Component
public class NutritionImportRelay {

    private final JdbcTemplate jdbc;
    private final ApplicationEventPublisher events;
    private final TransactionTemplate transaction;
    private final NutritionWorker worker;

    public NutritionImportRelay(JdbcTemplate jdbc, ApplicationEventPublisher events,
                                TransactionTemplate transaction, NutritionWorker worker) {
        this.jdbc = jdbc;
        this.events = events;
        this.transaction = transaction;
        this.worker = worker;
    }

    @Scheduled(fixedDelay = 5000)
    public void poll() {
        if (worker.isRunning()) { // wait for restart cleanup, and respect worker-enabled=false
            dispatchBatch();
        }
    }

    void dispatchBatch() {
        transaction.executeWithoutResult(status -> {
            // A persisted estimate (even FAILED) is final for this import. Never retry a provider failure.
            jdbc.update("""
                    DELETE FROM nutrition_import_outbox o USING recipes r
                    WHERE r.id = o.recipe_id AND (r.status <> 'PUBLISHED'
                        OR EXISTS (SELECT 1 FROM recipe_nutrition n WHERE n.recipe_id = o.recipe_id))
                    """);
            // Lease, don't delete: a crash before AFTER_COMMIT must not lose an unstarted estimate.
            List<Long> ids = jdbc.queryForList("""
                    WITH batch AS (
                        SELECT o.recipe_id FROM nutrition_import_outbox o
                        JOIN recipes r ON r.id = o.recipe_id
                        WHERE o.available_at <= now() AND r.status = 'PUBLISHED'
                        ORDER BY o.available_at, o.recipe_id LIMIT 50 FOR UPDATE OF o SKIP LOCKED
                    )
                    UPDATE nutrition_import_outbox o SET available_at = now() + interval '5 minutes'
                    FROM batch WHERE o.recipe_id = batch.recipe_id RETURNING o.recipe_id
                    """, Long.class);
            if (!ids.isEmpty()) {
                events.publishEvent(new RecipesImportedEvent(ids));
            }
        });
    }
}
