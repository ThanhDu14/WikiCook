package com.wikicook.nutrition.config;

import com.wikicook.nutrition.service.LlmPacer;
import com.wikicook.nutrition.service.NutritionValidator;
import com.wikicook.nutrition.service.Sleeper;
import java.time.Clock;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Registers {@link NutritionProperties} and the plain classes of the module. */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(NutritionProperties.class)
public class NutritionConfig {

    /** Plain Java on purpose (research R8); a bean only so the service gets it injected. */
    @Bean
    NutritionValidator nutritionValidator() {
        return new NutritionValidator();
    }

    @Bean
    LlmPacer nutritionLlmPacer(NutritionProperties properties, Clock clock) {
        return new LlmPacer(properties.minInterval(), clock, Sleeper.THREAD);
    }
}
