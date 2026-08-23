package com.bukovina.platform.support.authentication.adapter.ratelimit;

import com.bukovina.platform.support.authentication.AdminLoginRateLimitException;
import com.bukovina.platform.support.authentication.AdminLoginRateLimitProperties;
import com.bukovina.platform.support.authentication.AdminLoginRateLimiter;
import com.bukovina.platform.support.authentication.dto.AdminLoginRequest;
import com.bukovina.platform.support.authentication.ratelimit.AdminLoginRateLimitKey;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import java.time.Duration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(
    prefix = "rate-limit",
    name = "provider",
    havingValue = "in-memory",
    matchIfMissing = true)
public class InMemoryAdminLoginRateLimiter implements AdminLoginRateLimiter {

  private final AdminLoginRateLimitProperties properties;
  private final Cache<String, Bucket> buckets;

  public InMemoryAdminLoginRateLimiter(AdminLoginRateLimitProperties properties) {
    this.properties = properties;
    buckets =
        Caffeine.newBuilder()
            .maximumSize(properties.maxEntries())
            .expireAfterAccess(properties.cacheTtl())
            .build();
  }

  @Override
  public void consume(String clientIp, AdminLoginRequest request) {
    if (!properties.enabled()) {
      return;
    }
    Bucket bucket =
        buckets.get(AdminLoginRateLimitKey.from(clientIp, request), ignored -> newBucket());
    ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
    if (!probe.isConsumed()) {
      throw new AdminLoginRateLimitException(secondsUntil(probe.getNanosToWaitForRefill()));
    }
  }

  @Override
  public void reset(String clientIp, AdminLoginRequest request) {
    if (properties.enabled()) {
      buckets.invalidate(AdminLoginRateLimitKey.from(clientIp, request));
    }
  }

  private Bucket newBucket() {
    return Bucket.builder()
        .addLimit(
            limit ->
                limit
                    .capacity(properties.capacity())
                    .refillGreedy(properties.capacity(), properties.refillPeriod()))
        .build();
  }

  private long secondsUntil(long nanos) {
    long nanosPerSecond = Duration.ofSeconds(1).toNanos();
    return Math.max(1, (nanos + nanosPerSecond - 1) / nanosPerSecond);
  }
}
