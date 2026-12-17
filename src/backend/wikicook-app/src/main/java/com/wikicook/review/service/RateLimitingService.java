package com.wikicook.review.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.wikicook.review.exception.RateLimitExceededException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class RateLimitingService {

    private static final int MAX_REQUESTS = 5;
    private static final Duration WINDOW_DURATION = Duration.ofMinutes(10);

    // Key: "user:<userId>" (or "ip:<clientIp>" defensive fallback) -> List of submission timestamps
    private final Cache<String, List<Instant>> submissionCache;

    public RateLimitingService() {
        this.submissionCache = Caffeine.newBuilder()
                .expireAfterAccess(WINDOW_DURATION.plusMinutes(5))
                .maximumSize(50_000)
                .build();
    }

    /**
     * Checks if the authenticated user has exceeded the rate limit of 5 submissions per 10 minutes (FR-021).
     * Keyed strictly by {@code userId} when present so changing or spoofing IP headers cannot bypass the limit.
     * Throws RateLimitExceededException if exceeded; records the request timestamp otherwise.
     */
    public synchronized void checkRateLimit(Long userId, String clientIp) {
        String key = userId != null
                ? "user:" + userId
                : "ip:" + (clientIp != null && !clientIp.isBlank() ? clientIp : "unknown");
        Instant now = Instant.now();
        Instant windowStart = now.minus(WINDOW_DURATION);

        List<Instant> timestamps = submissionCache.get(key, k -> new ArrayList<>());
        if (timestamps == null) {
            timestamps = new ArrayList<>();
        }

        // Clean up timestamps older than window
        timestamps.removeIf(timestamp -> timestamp.isBefore(windowStart));

        if (timestamps.size() >= MAX_REQUESTS) {
            throw new RateLimitExceededException("Bạn gửi đánh giá quá nhanh. Vui lòng thử lại sau 10 phút.");
        }

        timestamps.add(now);
        submissionCache.put(key, timestamps);
    }
}

