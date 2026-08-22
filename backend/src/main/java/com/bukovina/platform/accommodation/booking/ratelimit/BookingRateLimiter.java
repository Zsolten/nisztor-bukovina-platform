package com.bukovina.platform.accommodation.booking.ratelimit;

public interface BookingRateLimiter {

  void consumeQuote(String clientIp);

  void consumeSubmission(String clientIp, String email);
}
