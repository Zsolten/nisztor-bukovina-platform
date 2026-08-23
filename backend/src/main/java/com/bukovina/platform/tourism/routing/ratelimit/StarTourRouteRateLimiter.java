package com.bukovina.platform.tourism.routing.ratelimit;

public interface StarTourRouteRateLimiter {
  void consumeCalculation(String clientIp);
}
