package com.bukovina.platform.tourism.startour.exception;

import com.bukovina.platform.tourism.routing.ratelimit.RouteRateLimitExceededException;
import com.bukovina.platform.tourism.startour.controller.StarTourController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = StarTourController.class)
class StarTourExceptionHandler {
  @ExceptionHandler(StarTourException.class)
  ResponseEntity<StarTourErrorResponse> requestError(StarTourException exception) {
    return ResponseEntity.status(exception.status())
        .body(new StarTourErrorResponse(exception.code()));
  }

  @ExceptionHandler(RouteRateLimitExceededException.class)
  ResponseEntity<StarTourErrorResponse> rateLimited(RouteRateLimitExceededException exception) {
    return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
        .body(new StarTourErrorResponse(exception.getMessage()));
  }

  record StarTourErrorResponse(String code) {}
}
