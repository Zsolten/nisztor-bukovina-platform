package com.bukovina.platform.tourism.recommendation.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(GeminiRecommendationProperties.class)
class RecommendationConfiguration {}
