package com.bukovina.platform.tourism.recommendation.controller;

import com.bukovina.platform.tourism.routing.ratelimit.RouteRateLimitExceededException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = ProgramRecommendationController.class)
class ProgramRecommendationExceptionHandler {
  @ExceptionHandler(RouteRateLimitExceededException.class)
  ResponseEntity<RecommendationErrorResponse> rateLimited(
      RouteRateLimitExceededException exception) {
    return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
        .body(new RecommendationErrorResponse(exception.getMessage()));
  }

  record RecommendationErrorResponse(String code) {}
}
