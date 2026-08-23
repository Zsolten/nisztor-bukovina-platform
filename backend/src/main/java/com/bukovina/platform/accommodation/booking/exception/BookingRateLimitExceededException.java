package com.bukovina.platform.accommodation.booking.exception;

public class BookingRateLimitExceededException extends RuntimeException {

  private final long retryAfterSeconds;

  public BookingRateLimitExceededException(long retryAfterSeconds) {
    super("BOOKING_RATE_LIMIT_EXCEEDED");
    this.retryAfterSeconds = retryAfterSeconds;
  }

  public long getRetryAfterSeconds() {
    return retryAfterSeconds;
  }
}
