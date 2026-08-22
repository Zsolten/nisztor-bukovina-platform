package com.bukovina.platform.support.authentication.adapter.ratelimit;

import com.bukovina.platform.shared.ratelimit.config.RateLimitProperties;
import com.bukovina.platform.shared.ratelimit.redis.RateLimitKeyHasher;
import com.bukovina.platform.shared.ratelimit.redis.RedisTokenBucketStore;
import com.bukovina.platform.shared.ratelimit.redis.RedisTokenBucketStore.ConsumptionResult;
import com.bukovina.platform.support.authentication.AdminLoginRateLimitException;
import com.bukovina.platform.support.authentication.AdminLoginRateLimitProperties;
import com.bukovina.platform.support.authentication.AdminLoginRateLimiter;
import com.bukovina.platform.support.authentication.dto.AdminLoginRequest;
import com.bukovina.platform.support.authentication.ratelimit.AdminLoginRateLimitKey;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "rate-limit", name = "provider", havingValue = "redis")
public class RedisAdminLoginRateLimiter implements AdminLoginRateLimiter {
  private static final String NAMESPACE = "admin-login";
  private final AdminLoginRateLimitProperties properties;
  private final RateLimitProperties rateLimitProperties;
  private final RateLimitKeyHasher keyHasher;
  private final RedisTokenBucketStore store;

  public RedisAdminLoginRateLimiter(
      AdminLoginRateLimitProperties properties,
      RateLimitProperties rateLimitProperties,
      RateLimitKeyHasher keyHasher,
      RedisTokenBucketStore store) {
    this.properties = properties;
    this.rateLimitProperties = rateLimitProperties;
    this.keyHasher = keyHasher;
    this.store = store;
  }

  @Override
  public void consume(String clientIp, AdminLoginRequest request) {
    if (!properties.enabled()) {
      return;
    }
    try {
      ConsumptionResult result =
          store.consume(
              key(clientIp, request),
              properties.capacity(),
              properties.refillPeriod(),
              properties.cacheTtl());
      if (!result.consumed()) {
        throw new AdminLoginRateLimitException(seconds(result.retryAfterMillis()));
      }
    } catch (AdminLoginRateLimitException exception) {
      throw exception;
    } catch (RuntimeException exception) {
      storageFailure(exception);
    }
  }

  @Override
  public void reset(String clientIp, AdminLoginRequest request) {
    if (!properties.enabled()) {
      return;
    }
    try {
      store.reset(key(clientIp, request));
    } catch (RuntimeException exception) {
      storageFailure(exception);
    }
  }

  private String key(String clientIp, AdminLoginRequest request) {
    return keyHasher.key(NAMESPACE, AdminLoginRateLimitKey.from(clientIp, request));
  }

  private void storageFailure(RuntimeException exception) {
    if (!rateLimitProperties.redis().failOpen()) {
      throw new IllegalStateException("REDIS_RATE_LIMIT_UNAVAILABLE", exception);
    }
  }

  private static long seconds(long millis) {
    return Math.max(1, (millis + 999) / 1000);
  }
}
