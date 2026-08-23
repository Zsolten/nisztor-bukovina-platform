package com.bukovina.platform.accommodation.booking.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

class BookingRateLimitExceptionHandlerTests {

  @Test
  void returnsRetryAfterWithStablePublicErrorCode() {
    ResponseEntity<BookingErrorResponse> response =
        new BookingExceptionHandler().rateLimited(new BookingRateLimitExceededException(17));

    assertEquals(429, response.getStatusCode().value());
    assertEquals("17", response.getHeaders().getFirst(HttpHeaders.RETRY_AFTER));
    assertEquals("BOOKING_RATE_LIMIT_EXCEEDED", response.getBody().code());
  }
}
