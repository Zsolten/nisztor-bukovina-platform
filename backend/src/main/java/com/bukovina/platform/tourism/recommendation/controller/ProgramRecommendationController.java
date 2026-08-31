package com.bukovina.platform.tourism.recommendation.controller;

import com.bukovina.platform.tourism.recommendation.dto.ProgramRecommendationRequest;
import com.bukovina.platform.tourism.recommendation.dto.ProgramRecommendationResponse;
import com.bukovina.platform.tourism.recommendation.service.ProgramRecommendationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProgramRecommendationController {
  private final ProgramRecommendationService service;

  public ProgramRecommendationController(ProgramRecommendationService service) {
    this.service = service;
  }

  @PostMapping("/api/tourism/program-recommendations")
  ProgramRecommendationResponse recommend(
      @Valid @RequestBody ProgramRecommendationRequest request, HttpServletRequest httpRequest) {
    return service.recommend(request, httpRequest.getRemoteAddr());
  }
}
