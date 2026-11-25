package com.wikicook.nutrition.service;

import com.wikicook.nutrition.config.NutritionProperties;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.atomic.AtomicLong;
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

    private static final Comparator<Entry> ORDER = Comparator.<Entry>comparingInt(entry -> entry.task().priority())
            .thenComparingLong(Entry::sequence);

    private final int capacity;
    private final PriorityBlockingQueue<Entry> waiting = new PriorityBlockingQueue<>(64, ORDER);
    private final AtomicLong sequence = new AtomicLong();
    /** Recipe id → tasks waiting or running. */
    private final Map<Long, Integer> active = new ConcurrentHashMap<>();

    @Autowired
    public NutritionQueue(NutritionProperties properties) {
        this(properties.queueCapacity());
    }

    NutritionQueue(int capacity) {
        this.capacity = capacity;
    }

    /** @return {@code false} when the queue is full; the task is not kept */
    public synchronized boolean offer(NutritionTask task) {
        if (waiting.size() >= capacity) {
            return false;
        }
        active.merge(task.recipeId(), 1, Integer::sum);
        waiting.add(new Entry(task, sequence.incrementAndGet()));
        return true;
    }

    /** Waits for the next task; it counts as queued until {@link #done}. */
    public NutritionTask take() throws InterruptedException {
        return waiting.take().task();
    }

    /** Ends a task taken with {@link #take}, whatever its outcome: a failure is never put back (FR-006). */
    public void done(NutritionTask task) {
        active.computeIfPresent(task.recipeId(), (id, count) -> count > 1 ? count - 1 : null);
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
    }
}
