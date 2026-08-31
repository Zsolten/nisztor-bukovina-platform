package com.bukovina.platform.tourism.recommendation.dto;

import java.util.List;

public record ProgramRecommendationResponse(
    RecommendationRouteBaseResponse routeBase,
    List<RecommendationAlternativeResponse> alternatives,
    boolean aiEnhanced) {}
