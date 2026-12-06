package com.wikicook.nutrition.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.ai.quota.AiTrigger;
import com.wikicook.support.MutableClock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** T028: priority, capacity and pacing of the background estimates (research R3, NFR-001, FR-006). */
class NutritionQueueTest {

    private static final Instant T0 = Instant.parse("2026-11-25T03:00:00Z");

    private static NutritionTask task(long recipeId, AiTrigger trigger) {
        return new NutritionTask(recipeId, "f".repeat(64), trigger, null, T0);
    }

    private static List<Long> drain(NutritionQueue queue) throws InterruptedException {
        List<Long> order = new ArrayList<>();
        while (queue.size() > 0) {
            NutritionTask next = queue.take();
            order.add(next.recipeId());
            queue.done(next);
        }
        return order;
    }

    @Nested
    class Queue {

        @Test
        void aSecondTaskForTheSameInputIsDroppedUntilTheFirstIsDone() throws InterruptedException { // T054
            NutritionQueue queue = new NutritionQueue(10);
            assertThat(queue.offer(task(1, AiTrigger.APPROVAL))).isTrue();
            assertThat(queue.offer(task(1, AiTrigger.ADMIN_RECALC))).isTrue();
            assertThat(queue.size()).isEqualTo(1);

            NutritionTask running = queue.take();
            assertThat(queue.offer(task(1, AiTrigger.REVISION))).isTrue();
            assertThat(queue.size()).isZero();

            queue.done(running);
            assertThat(queue.offer(task(1, AiTrigger.REVISION))).isTrue();
            assertThat(queue.size()).isEqualTo(1);
        }

        @Test
        void publishedRecipesGoBeforeImportsAndEqualOnesStayInOrder() throws InterruptedException {
            NutritionQueue queue = new NutritionQueue(10);
            queue.offer(task(1, AiTrigger.IMPORT));
            queue.offer(task(2, AiTrigger.IMPORT));
            queue.offer(task(3, AiTrigger.APPROVAL));
            queue.offer(task(4, AiTrigger.IMPORT));
            queue.offer(task(5, AiTrigger.REVISION));
            queue.offer(task(6, AiTrigger.ADMIN_RECALC));

            assertThat(drain(queue)).containsExactly(3L, 5L, 6L, 1L, 2L, 4L);
        }

        @Test
        void aFullQueueRefusesNewTasks() throws InterruptedException {
            NutritionQueue queue = new NutritionQueue(2);

            assertThat(queue.offer(task(1, AiTrigger.IMPORT))).isTrue();
            assertThat(queue.offer(task(2, AiTrigger.IMPORT))).isTrue();
            assertThat(queue.offer(task(3, AiTrigger.APPROVAL))).isFalse();
            assertThat(queue.isQueued(3)).isFalse();

            queue.done(queue.take());
            assertThat(queue.offer(task(3, AiTrigger.APPROVAL))).isTrue();
        }

        @Test
        void isQueuedWhileWaitingOrRunning() throws InterruptedException {
            NutritionQueue queue = new NutritionQueue(10);
            queue.offer(task(7, AiTrigger.APPROVAL));
            assertThat(queue.isQueued(7)).isTrue();

            NutritionTask running = queue.take();
            assertThat(queue.isQueued(7)).as("running").isTrue();
            assertThat(queue.size()).isZero();

            queue.done(running);
            assertThat(queue.isQueued(7)).isFalse();
        }

        @Test
        void pendingListsWaitingTasksInTakeOrder() {
            NutritionQueue queue = new NutritionQueue(10);
            queue.offer(task(1, AiTrigger.IMPORT));
            queue.offer(task(2, AiTrigger.APPROVAL));

            assertThat(queue.pending()).extracting(NutritionTask::recipeId).containsExactly(2L, 1L);
        }
    }

    @Nested
    class Pacer {

        private final MutableClock clock = new MutableClock();
        private final List<Duration> sleeps = new ArrayList<>();
        private final Sleeper sleeper = duration -> {
            sleeps.add(duration);
            clock.advance(duration);
        };

        @Test
        void keepsTheMinimumIntervalBetweenTwoCalls() throws InterruptedException {
            clock.set(T0);
            LlmPacer pacer = new LlmPacer(Duration.ofSeconds(4), clock, sleeper);

            pacer.awaitTurn();
            clock.advance(Duration.ofSeconds(1)); // the first call took 1 s
            pacer.awaitTurn();
            clock.advance(Duration.ofSeconds(10)); // a long pause in between
            pacer.awaitTurn();

            assertThat(sleeps).containsExactly(Duration.ofSeconds(3));
        }

        @Test
        void zeroIntervalNeverSleeps() throws InterruptedException {
            LlmPacer pacer = new LlmPacer(Duration.ZERO, clock, sleeper);
            pacer.awaitTurn();
            pacer.awaitTurn();
            assertThat(sleeps).isEmpty();
        }
    }

    @Nested
    class Worker {

        @Test
        void processesTasksOneByOneAndNeverRequeuesAFailure() throws InterruptedException { // FR-006
            NutritionQueue queue = new NutritionQueue(10);
            List<Long> processed = new ArrayList<>();
            NutritionWorker worker = new NutritionWorker(queue, next -> {
                processed.add(next.recipeId());
                if (next.recipeId() == 1) {
                    throw new IllegalStateException("estimate failed");
                }
            });
            queue.offer(task(1, AiTrigger.APPROVAL));
            queue.offer(task(2, AiTrigger.APPROVAL));

            worker.runOnce();
            worker.runOnce();

            assertThat(processed).containsExactly(1L, 2L);
            assertThat(queue.size()).isZero();
            assertThat(queue.isQueued(1)).isFalse();
            assertThat(queue.isQueued(2)).isFalse();
        }

        @Test
        void startUpCleansInterruptedWorkFirstAndStartsNothingWhenDisabled() { // research R4
            List<String> calls = new ArrayList<>();
            InterruptedEstimatesCleaner cleaner = org.mockito.Mockito.mock(InterruptedEstimatesCleaner.class);
            org.mockito.Mockito.doAnswer(invocation -> calls.add("clean")).when(cleaner).cleanUp();
            NutritionWorker worker = new NutritionWorker(new NutritionQueue(10), next -> calls.add("process"),
                    cleaner, false);

            worker.onApplicationReady();

            assertThat(calls).containsExactly("clean");
            assertThat(worker.isRunning()).isFalse();
        }

        @Test
        void startUpStartsOneWorkerThreadAfterTheCleanUp() throws InterruptedException {
            InterruptedEstimatesCleaner cleaner = org.mockito.Mockito.mock(InterruptedEstimatesCleaner.class);
            NutritionQueue queue = new NutritionQueue(10);
            java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
            NutritionWorker worker = new NutritionWorker(queue, next -> done.countDown(), cleaner, true);

            worker.onApplicationReady();
            queue.offer(task(9, AiTrigger.APPROVAL));

            assertThat(done.await(5, java.util.concurrent.TimeUnit.SECONDS)).isTrue();
            assertThat(worker.isRunning()).isTrue();
            org.mockito.Mockito.verify(cleaner).cleanUp();
            worker.stop();
            assertThat(worker.isRunning()).isFalse();
        }
    }
}
