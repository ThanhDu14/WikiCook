package com.wikicook.nutrition.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * {@code wikicook.ai.nutrition.*} (spec 090 research R3). The API key and the daily cap are shared with 031 and live in
 * {@code AiProperties}; this only holds the queue of the nutrition worker and the prompt version.
 *
 * @param queueCapacity jobs waiting at most; a full queue fails the estimate with {@code QUEUE_FULL}
 * @param minInterval   pause between two LLM calls of the worker, to stay under the provider's free tier
 * @param promptVersion file {@code prompts/nutrition.<version>.txt}
 * @param workerEnabled start the background worker on start-up; tests that inspect the queue turn it off
 */
@Validated
@ConfigurationProperties("wikicook.ai.nutrition")
public record NutritionProperties(
        @Min(1) @DefaultValue("5000") int queueCapacity,
        @NotNull @DefaultValue("4s") Duration minInterval,
        @NotBlank @DefaultValue("v1") String promptVersion,
        @DefaultValue("true") boolean workerEnabled) {
}
