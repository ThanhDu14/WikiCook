package com.wikicook.nutrition.service;

import java.time.Duration;

/** Waits; replaced in tests so pacing needs no real sleep. */
@FunctionalInterface
public interface Sleeper {

    Sleeper THREAD = duration -> Thread.sleep(duration);

    void sleep(Duration duration) throws InterruptedException;
}
