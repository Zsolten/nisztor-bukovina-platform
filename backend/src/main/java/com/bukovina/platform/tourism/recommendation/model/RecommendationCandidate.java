package com.bukovina.platform.tourism.recommendation.model;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

public record RecommendationCandidate(
    UUID id,
    String slug,
    String name,
    String shortDescription,
    BigDecimal latitude,
    BigDecimal longitude,
    String googleMapsUrl,
    int visitDurationMinutes,
    PhysicalLoad physicalLoad,
    Set<InterestType> interests) {}
