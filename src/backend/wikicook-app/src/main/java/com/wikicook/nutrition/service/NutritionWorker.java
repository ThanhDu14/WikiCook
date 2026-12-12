package com.wikicook.nutrition.service;

import com.wikicook.nutrition.config.NutritionProperties;
import jakarta.annotation.PreDestroy;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * The single background worker of the nutrition queue (research R3): one virtual thread takes tasks one by one. It
 * starts when the application is ready, right after {@link InterruptedEstimatesCleaner}, and stops on shutdown.
 */
@Component
public class NutritionWorker {

    private static final Logger log = LoggerFactory.getLogger(NutritionWorker.class);

    private final NutritionQueue queue;
    private final Consumer<NutritionTask> processor;
    private final InterruptedEstimatesCleaner cleaner;
    private final boolean enabled;
    private volatile Thread thread;

    @Autowired
    public NutritionWorker(NutritionQueue queue, EstimationService estimations, InterruptedEstimatesCleaner cleaner,
                           NutritionProperties properties) {
        this(queue, estimations::process, cleaner, properties.workerEnabled());
    }

    NutritionWorker(NutritionQueue queue, Consumer<NutritionTask> processor, InterruptedEstimatesCleaner cleaner,
                    boolean enabled) {
        this.queue = queue;
        this.processor = processor;
        this.cleaner = cleaner;
        this.enabled = enabled;
    }

    /** For tests: a worker that only processes, without a cleaner or a thread. */
    NutritionWorker(NutritionQueue queue, Consumer<NutritionTask> processor) {
        this(queue, processor, null, false);
    }

    @EventListener(ApplicationReadyEvent.class)
    public synchronized void onApplicationReady() {
        if (cleaner != null) {
            cleaner.cleanUp();
        }
        if (enabled && thread == null) {
            thread = Thread.ofVirtual().name("nutrition-worker").start(this::loop);
        }
    }

    public boolean isRunning() {
        Thread current = thread;
        return current != null && current.isAlive();
    }

    @PreDestroy
    public synchronized void stop() {
        Thread current = thread;
        thread = null;
        if (current != null) {
            current.interrupt();
            try {
                current.join(5_000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void loop() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                runOnce();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Takes one task and processes it; an exception ends that task only (FR-006: never retried). */
    void runOnce() throws InterruptedException {
        NutritionTask task = queue.take();
        try {
            processor.accept(task);
        } catch (RuntimeException e) {
            log.warn("Nutrition estimate of recipe {} ended with {}", task.recipeId(), e.getClass().getSimpleName());
        } finally {
            queue.done(task);
        }
    }
}
