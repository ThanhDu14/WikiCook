package com.wikicook.nutrition.service;

import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * On start-up, estimates still {@code CALCULATING} were lost with the previous process: they become
 * {@code FAILED / INTERRUPTED}, without calling the AI or queueing them again (research R4, FR-006). An administrator
 * recalculates them. The attempt that was running and the recalculations still queued are written to the history as
 * interrupted too, so the administrator sees which to ask for again. Run by {@link NutritionWorker} before it takes any task.
 */
@Component
public class InterruptedEstimatesCleaner {

    private static final Logger log = LoggerFactory.getLogger(InterruptedEstimatesCleaner.class);

    private final RecipeNutritionRepository rows;

    public InterruptedEstimatesCleaner(RecipeNutritionRepository rows) {
        this.rows = rows;
    }

    public void cleanUp() {
        rows.closeInterruptedAttempts();
        rows.recordLostRecalculations();
        int interrupted = rows.markAllCalculatingInterrupted();
        if (interrupted > 0) {
            log.info("Nutrition: {} estimates interrupted by the restart, left for an administrator", interrupted);
        }
    }
}
