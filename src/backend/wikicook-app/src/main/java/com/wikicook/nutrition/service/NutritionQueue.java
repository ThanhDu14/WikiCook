package com.wikicook.nutrition.service;

import com.wikicook.nutrition.config.NutritionProperties;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * In-memory queue of estimates (research R3): approvals, revisions and admin recalculations before imports, first in
 * first out within a priority. Bounded by {@code queue-capacity}; a full queue refuses the task and the caller fails
 * the estimate with {@code QUEUE_FULL}. Lost on restart on purpose (research R4).
 */
@Component
public class NutritionQueue {

    private record Entry(NutritionTask task, long sequence) {
    }

    private static final Logger log = LoggerFactory.getLogger(NutritionQueue.class);

    private static final Comparator<Entry> ORDER = Comparator.<Entry>comparingInt(entry -> entry.task().priority())
            .thenComparingLong(Entry::sequence);

    private final int capacity;
    private final PriorityBlockingQueue<Entry> waiting = new PriorityBlockingQueue<>(64, ORDER);
    private final AtomicLong sequence = new AtomicLong();
    /** Recipe id → tasks waiting or running. */
    private final Map<Long, Integer> active = new ConcurrentHashMap<>();
    /** (recipe id, fingerprint) of the tasks waiting or running: a second one for the same input is dropped. */
    private final Set<Key> inputs = ConcurrentHashMap.newKeySet();

    private record Key(long recipeId, String fingerprint) {
        static Key of(NutritionTask task) {
            return new Key(task.recipeId(), task.fingerprint());
        }
    }

    @Autowired
    public NutritionQueue(NutritionProperties properties) {
        this(properties.queueCapacity());
    }

    NutritionQueue(int capacity) {
        this.capacity = capacity;
    }

    /**
     * A task for an input already waiting or running is accepted but dropped: the AI is asked once (edge case "two
     * triggers").
     *
     * @return {@code false} when the queue is full; the task is not kept
     */
    public synchronized boolean offer(NutritionTask task) {
        if (inputs.contains(Key.of(task))) {
            log.debug("Nutrition task for recipe {} dropped: the same input is already queued", task.recipeId());
            return true;
        }
        if (waiting.size() >= capacity) {
            return false;
        }
        inputs.add(Key.of(task));
        active.merge(task.recipeId(), 1, Integer::sum);
        waiting.add(new Entry(task, sequence.incrementAndGet()));
        return true;
    }

    /** Waits for the next task; it counts as queued until {@link #done}. */
    public NutritionTask take() throws InterruptedException {
        return waiting.take().task();
    }

    /** Ends a task taken with {@link #take}, whatever its outcome: a failure is never put back (FR-006). */
    public synchronized void done(NutritionTask task) {
        inputs.remove(Key.of(task));
        active.computeIfPresent(task.recipeId(), (id, count) -> count > 1 ? count - 1 : null);
    }

    /** Whether a task for this exact input is waiting or running (409 {@code ALREADY_QUEUED}). */
    public boolean contains(long recipeId, String fingerprint) {
        return inputs.contains(new Key(recipeId, fingerprint));
    }

    /** Waiting or running (FR-023 column "queued"). */
    public boolean isQueued(long recipeId) {
        return active.containsKey(recipeId);
    }

    /** Tasks waiting, in the order they will be taken. */
    public List<NutritionTask> pending() {
        return waiting.stream().sorted(ORDER).map(Entry::task).toList();
    }

    public int size() {
        return waiting.size();
    }

    /** Tests only: forget everything. */
    synchronized void clear() {
        waiting.clear();
        active.clear();
        inputs.clear();
    }
}
