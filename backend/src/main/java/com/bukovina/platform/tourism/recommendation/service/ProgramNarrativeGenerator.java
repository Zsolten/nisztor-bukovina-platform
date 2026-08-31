package com.bukovina.platform.tourism.recommendation.service;

import com.bukovina.platform.tourism.recommendation.dto.ProgramRecommendationRequest;
import com.bukovina.platform.tourism.recommendation.dto.RecommendationAlternativeResponse;
import java.util.List;
import java.util.Map;

public interface ProgramNarrativeGenerator {
  Map<String, Narrative> generate(
      ProgramRecommendationRequest request, List<RecommendationAlternativeResponse> alternatives);

  record Narrative(String title, String summary) {}
}
