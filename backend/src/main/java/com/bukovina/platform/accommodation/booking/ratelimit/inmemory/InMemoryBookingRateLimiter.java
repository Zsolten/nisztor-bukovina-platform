package com.bukovina.platform.accommodation.booking.ratelimit.inmemory;

import com.bukovina.platform.accommodation.booking.ratelimit.BookingRateLimitExceededException;
import com.bukovina.platform.accommodation.booking.ratelimit.BookingRateLimitKey;
import com.bukovina.platform.accommodation.booking.ratelimit.BookingRateLimitProperties;
import com.bukovina.platform.accommodation.booking.ratelimit.BookingRateLimiter;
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
public class InMemoryBookingRateLimiter implements BookingRateLimiter {

  private final BookingRateLimitProperties properties;
  private final Cache<String, Bucket> buckets;

  public InMemoryBookingRateLimiter(BookingRateLimitProperties properties) {
    this.properties = properties;
    buckets =
        Caffeine.newBuilder()
            .maximumSize(properties.maxEntries())
            .expireAfterAccess(properties.cacheTtl())
            .build();
  }

  @Override
  public void consumeQuote(String clientIp) {
    if (!properties.enabled()) {
      return;
    }
    consume(
        BookingRateLimitKey.quoteIp(clientIp),
        properties.quoteIpCapacity(),
        properties.quoteIpRefillPeriod());
  }

  @Override
  public synchronized void consumeSubmission(String clientIp, String email) {
    if (!properties.enabled()) {
      return;
    }
    consume(
        BookingRateLimitKey.submitIp(clientIp),
        properties.submitIpCapacity(),
        properties.submitIpRefillPeriod());
    consume(
        BookingRateLimitKey.submitEmail(email),
        properties.submitEmailCapacity(),
        properties.submitEmailRefillPeriod());
  }

  private void consume(String key, int capacity, Duration refillPeriod) {
    ConsumptionProbe probe =
        buckets
            .get(key, ignored -> newBucket(capacity, refillPeriod))
            .tryConsumeAndReturnRemaining(1);
    if (!probe.isConsumed()) {
      throw limited(probe.getNanosToWaitForRefill());
    }
  }

  private static Bucket newBucket(int capacity, Duration refillPeriod) {
    return Bucket.builder()
        .addLimit(limit -> limit.capacity(capacity).refillGreedy(capacity, refillPeriod))
        .build();
  }

  private static BookingRateLimitExceededException limited(long nanosToWait) {
    long second = Duration.ofSeconds(1).toNanos();
    return new BookingRateLimitExceededException(Math.max(1, (nanosToWait + second - 1) / second));
  }
}
