package com.bukovina.platform.tourism.recommendation.dto;

import com.bukovina.platform.tourism.recommendation.model.PhysicalLoad;

public record RecommendationStopResponse(
    String slug,
    String name,
    String shortDescription,
    String googleMapsUrl,
    int visitDurationMinutes,
    PhysicalLoad physicalLoad,
    Integer aiPreferenceScore,
    String aiPreferenceReason) {}
