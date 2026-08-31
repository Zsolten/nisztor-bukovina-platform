package com.bukovina.platform.tourism.recommendation.model;

import java.math.BigDecimal;

public record RecommendationRouteBase(
    String slug, String name, BigDecimal latitude, BigDecimal longitude) {}
