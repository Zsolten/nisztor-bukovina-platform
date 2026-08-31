package com.bukovina.platform.tourism.recommendation.dto;

import java.util.List;

public record RecommendationAlternativeResponse(
    String id,
    String title,
    String summary,
    List<RecommendationStopResponse> stops,
    int travelDistanceMeters,
    int travelDurationMinutes,
    int visitDurationMinutes,
    int breakDurationMinutes,
    int totalDurationMinutes,
    boolean exactRoute) {}
