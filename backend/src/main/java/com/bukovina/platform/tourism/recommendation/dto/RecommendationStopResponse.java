package com.bukovina.platform.tourism.recommendation.dto;

public record RecommendationStopResponse(
    String slug,
    String name,
    String shortDescription,
    String googleMapsUrl,
    int visitDurationMinutes) {}
