package com.bukovina.platform.accommodation.booking.ratelimit.redis;

import com.bukovina.platform.accommodation.booking.exception.BookingRateLimitExceededException;
import com.bukovina.platform.accommodation.booking.ratelimit.BookingRateLimitKey;
import com.bukovina.platform.accommodation.booking.ratelimit.BookingRateLimitProperties;
import com.bukovina.platform.accommodation.booking.ratelimit.BookingRateLimiter;
import com.bukovina.platform.infrastructure.ratelimit.config.RateLimitProperties;
import com.bukovina.platform.infrastructure.ratelimit.redis.RateLimitKeyHasher;
import com.bukovina.platform.infrastructure.ratelimit.redis.RedisTokenBucketStore;
import com.bukovina.platform.infrastructure.ratelimit.redis.RedisTokenBucketStore.ConsumptionResult;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "rate-limit", name = "provider", havingValue = "redis")
public class RedisBookingRateLimiter implements BookingRateLimiter {

  private static final String NAMESPACE = "public-booking";
  private final BookingRateLimitProperties properties;
  private final RateLimitProperties rateLimitProperties;
  private final RateLimitKeyHasher keyHasher;
  private final RedisTokenBucketStore store;

  public RedisBookingRateLimiter(
      BookingRateLimitProperties properties,
      RateLimitProperties rateLimitProperties,
      RateLimitKeyHasher keyHasher,
      RedisTokenBucketStore store) {
    this.properties = properties;
    this.rateLimitProperties = rateLimitProperties;
    this.keyHasher = keyHasher;
    this.store = store;
  }

  @Override
  public void consumeQuote(String clientIp) {
    if (!properties.enabled()) {
      return;
    }
    execute(
        () ->
            store.consume(
                key(BookingRateLimitKey.quoteIp(clientIp)),
                properties.quoteIpCapacity(),
                properties.quoteIpRefillPeriod(),
                properties.cacheTtl()));
  }

  @Override
  public void consumeSubmission(String clientIp, String email) {
    if (!properties.enabled()) {
      return;
    }
    execute(
        () ->
            store.consumePair(
                key(BookingRateLimitKey.submitIp(clientIp)),
                properties.submitIpCapacity(),
                properties.submitIpRefillPeriod(),
                key(BookingRateLimitKey.submitEmail(email)),
                properties.submitEmailCapacity(),
                properties.submitEmailRefillPeriod(),
                properties.cacheTtl()));
  }

  private void execute(RateLimitOperation operation) {
    try {
      ConsumptionResult result = operation.consume();
      if (!result.consumed()) {
        throw new BookingRateLimitExceededException(seconds(result.retryAfterMillis()));
      }
    } catch (BookingRateLimitExceededException exception) {
      throw exception;
    } catch (RuntimeException exception) {
      if (!rateLimitProperties.redis().failOpen()) {
        throw new IllegalStateException("REDIS_RATE_LIMIT_UNAVAILABLE", exception);
      }
    }
  }

  private String key(String value) {
    return keyHasher.key(NAMESPACE, value);
  }

  private static long seconds(long millis) {
    return Math.max(1, (millis + 999) / 1000);
  }

  @FunctionalInterface
  private interface RateLimitOperation {
    ConsumptionResult consume();
  }
}
