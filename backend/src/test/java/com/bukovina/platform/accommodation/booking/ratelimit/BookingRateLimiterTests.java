package com.bukovina.platform.accommodation.booking.ratelimit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bukovina.platform.accommodation.booking.exception.BookingRateLimitExceededException;
import com.bukovina.platform.accommodation.booking.ratelimit.inmemory.InMemoryBookingRateLimiter;
import java.time.Duration;
import org.junit.jupiter.api.Test;

class BookingRateLimiterTests {

  @Test
  void limitsQuotesByIp() {
    BookingRateLimiter limiter = new InMemoryBookingRateLimiter(properties(1, 10, 10));

    limiter.consumeQuote("192.0.2.10");

    assertThrows(BookingRateLimitExceededException.class, () -> limiter.consumeQuote("192.0.2.10"));
    limiter.consumeQuote("192.0.2.11");
  }

  @Test
  void limitsSubmissionsByNormalizedHashedEmailAcrossIps() {
    BookingRateLimiter limiter = new InMemoryBookingRateLimiter(properties(10, 10, 1));

    limiter.consumeSubmission("192.0.2.20", "Guest@Example.com");

    assertThrows(
        BookingRateLimitExceededException.class,
        () -> limiter.consumeSubmission("192.0.2.21", " guest@example.COM "));
    assertEquals(
        BookingRateLimitKey.submitEmail("Guest@Example.com"),
        BookingRateLimitKey.submitEmail(" guest@example.COM "));
    assertFalse(BookingRateLimitKey.submitEmail("Guest@Example.com").contains("guest@example.com"));
  }

  private BookingRateLimitProperties properties(
      int quoteCapacity, int submitIpCapacity, int submitEmailCapacity) {
    return new BookingRateLimitProperties(
        true,
        quoteCapacity,
        Duration.ofMinutes(1),
        submitIpCapacity,
        Duration.ofHours(1),
        submitEmailCapacity,
        Duration.ofHours(1),
        Duration.ofHours(2),
        100,
        32_768);
  }
}
