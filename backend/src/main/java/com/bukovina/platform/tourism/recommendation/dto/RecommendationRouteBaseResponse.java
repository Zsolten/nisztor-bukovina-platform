package com.bukovina.platform.tourism.recommendation.dto;

import java.math.BigDecimal;

public record RecommendationRouteBaseResponse(
    String slug, String name, BigDecimal latitude, BigDecimal longitude) {}
