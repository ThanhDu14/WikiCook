package com.wikicook.nutrition.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/** Registers {@link NutritionProperties}. */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(NutritionProperties.class)
public class NutritionConfig {
}
