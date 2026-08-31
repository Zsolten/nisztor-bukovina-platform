package com.bukovina.platform.tourism.recommendation.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "tourism.recommendation.gemini")
public record GeminiRecommendationProperties(
    boolean enabled, String apiKey, String model, String baseUrl) {}
