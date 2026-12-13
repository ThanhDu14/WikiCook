package com.wikicook.nutrition.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

/**
 * Keeps at least {@code min-interval} between two LLM calls of the worker, so a seed import stays under the provider's
 * requests per minute (research R3). Only estimates that really call the LLM wait.
 */
public class LlmPacer {

    private final Duration minInterval;
    private final Clock clock;
    private final Sleeper sleeper;
    private Instant lastCall;

    public LlmPacer(Duration minInterval, Clock clock, Sleeper sleeper) {
        this.minInterval = minInterval;
        this.clock = clock;
        this.sleeper = sleeper;
    }

    /** Waits until the next call is allowed, then records it as made now. */
    public synchronized void awaitTurn() throws InterruptedException {
        if (lastCall != null) {
            Duration wait = Duration.between(clock.instant(), lastCall.plus(minInterval));
            if (wait.isPositive()) {
                sleeper.sleep(wait);
            }
        }
        lastCall = clock.instant();
    }
}
