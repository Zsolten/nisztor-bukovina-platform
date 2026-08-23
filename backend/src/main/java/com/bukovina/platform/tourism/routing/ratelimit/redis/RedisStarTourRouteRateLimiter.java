package com.bukovina.platform.tourism.routing.ratelimit.redis;

import com.bukovina.platform.infrastructure.ratelimit.config.RateLimitProperties;
import com.bukovina.platform.infrastructure.ratelimit.redis.RateLimitKeyHasher;
import com.bukovina.platform.infrastructure.ratelimit.redis.RedisTokenBucketStore;
import com.bukovina.platform.infrastructure.ratelimit.redis.RedisTokenBucketStore.ConsumptionResult;
import com.bukovina.platform.tourism.routing.ratelimit.RouteRateLimitExceededException;
import com.bukovina.platform.tourism.routing.ratelimit.StarTourRouteRateLimitProperties;
import com.bukovina.platform.tourism.routing.ratelimit.StarTourRouteRateLimiter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "rate-limit", name = "provider", havingValue = "redis")
public class RedisStarTourRouteRateLimiter implements StarTourRouteRateLimiter {
  private static final String NAMESPACE = "star-tour-route";
  private static final String GLOBAL_KEY = "global\u0000all";
  private static final String UNKNOWN_CLIENT = "unknown";
  private final StarTourRouteRateLimitProperties properties;
  private final RateLimitProperties rateLimitProperties;
  private final RateLimitKeyHasher keyHasher;
  private final RedisTokenBucketStore store;

  public RedisStarTourRouteRateLimiter(
      StarTourRouteRateLimitProperties properties,
      RateLimitProperties rateLimitProperties,
      RateLimitKeyHasher keyHasher,
      RedisTokenBucketStore store) {
    this.properties = properties;
    this.rateLimitProperties = rateLimitProperties;
    this.keyHasher = keyHasher;
    this.store = store;
  }

  @Override
  public void consumeCalculation(String clientIp) {
    if (!properties.enabled()) {
      return;
    }
    try {
      ConsumptionResult result =
          store.consumePair(
              keyHasher.key(NAMESPACE, GLOBAL_KEY),
              properties.globalCapacity(),
              properties.globalRefillPeriod(),
              keyHasher.key(NAMESPACE, "client\u0000" + normalize(clientIp)),
              properties.clientCapacity(),
              properties.clientRefillPeriod(),
              properties.cacheTtl());
      if (!result.consumed()) {
        throw new RouteRateLimitExceededException(seconds(result.retryAfterMillis()));
      }
    } catch (RouteRateLimitExceededException exception) {
      throw exception;
    } catch (RuntimeException exception) {
      if (!rateLimitProperties.redis().failOpen()) {
        throw new IllegalStateException("REDIS_RATE_LIMIT_UNAVAILABLE", exception);
      }
    }
  }

  private static String normalize(String clientIp) {
    return clientIp == null || clientIp.isBlank() ? UNKNOWN_CLIENT : clientIp;
  }

  private static long seconds(long millis) {
    return Math.max(1, (millis + 999) / 1000);
  }
}
