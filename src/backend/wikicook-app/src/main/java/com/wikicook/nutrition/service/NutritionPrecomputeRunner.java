package com.wikicook.nutrition.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

/**
 * Runs {@link NutritionPrecompute} in a process of its own and exits (tools/nutrition-precompute/run.sh). It ends
 * before the application is ready, so the queue worker and the restart clean-up never start next to the real app.
 */
@Component
@ConditionalOnProperty("wikicook.ai.nutrition.precompute.limit")
class NutritionPrecomputeRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(NutritionPrecomputeRunner.class);

    private final NutritionPrecompute precompute;
    private final ConfigurableApplicationContext context;
    private final int limit;
    private final int batchSize;
    private final int shard;
    private final int shards;

    NutritionPrecomputeRunner(NutritionPrecompute precompute, ConfigurableApplicationContext context,
                              @Value("${wikicook.ai.nutrition.precompute.limit}") int limit,
                              @Value("${wikicook.ai.nutrition.precompute.batch-size:10}") int batchSize,
                              @Value("${wikicook.ai.nutrition.precompute.shard:0}") int shard,
                              @Value("${wikicook.ai.nutrition.precompute.shards:1}") int shards) {
        if (shards < 1 || shard < 0 || shard >= shards) {
            throw new IllegalArgumentException("precompute.shard must be between 0 and precompute.shards - 1");
        }
        this.precompute = precompute;
        this.context = context;
        this.limit = limit;
        this.batchSize = Math.clamp(batchSize, 1, 20);
        this.shard = shard;
        this.shards = shards;
    }

    @Override
    public void run(ApplicationArguments args) throws InterruptedException {
        NutritionPrecompute.Summary summary = precompute.run(limit, batchSize, shard, shards);
        log.info("Nutrition precompute finished: {}", summary);
        System.exit(SpringApplication.exit(context, () -> summary.stoppedEarly() ? 2 : 0));
    }
}
