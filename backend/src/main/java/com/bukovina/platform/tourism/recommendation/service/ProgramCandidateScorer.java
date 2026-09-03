package com.bukovina.platform.tourism.recommendation.service;

import com.bukovina.platform.tourism.recommendation.dto.ProgramRecommendationRequest;
import com.bukovina.platform.tourism.recommendation.model.RecommendationCandidate;
import java.util.List;
import java.util.Map;

public interface ProgramCandidateScorer {
  Map<String, CandidateScore> score(
      ProgramRecommendationRequest request, List<RecommendationCandidate> candidates);

  record CandidateScore(int value, String reason) {}
}
