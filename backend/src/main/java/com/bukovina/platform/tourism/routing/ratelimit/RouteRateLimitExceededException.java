package com.bukovina.platform.tourism.routing.ratelimit;

public class RouteRateLimitExceededException extends RuntimeException {
  private final long retryAfterSeconds;

  public RouteRateLimitExceededException(long retryAfterSeconds) {
    super("STAR_TOUR_ROUTE_RATE_LIMITED_" + retryAfterSeconds);
    this.retryAfterSeconds = retryAfterSeconds;
  }

  public long retryAfterSeconds() {
    return retryAfterSeconds;
  }
}
