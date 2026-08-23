package com.bukovina.platform.accommodation.booking.ratelimit.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bukovina.platform.accommodation.booking.ratelimit.BookingRateLimitProperties;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class BookingRequestBodySizeFilterTests {

  @Test
  void rejectsOversizedChunkedBodiesBeforeControllerInvocation() throws Exception {
    BookingRequestBodySizeFilter filter = filter(8);
    MockHttpServletRequest request =
        new MockHttpServletRequest("POST", "/api/booking-requests") {
          @Override
          public long getContentLengthLong() {
            return -1;
          }
        };
    request.setContent("123456789".getBytes(StandardCharsets.UTF_8));
    MockHttpServletResponse response = new MockHttpServletResponse();
    AtomicBoolean invoked = new AtomicBoolean();

    filter.doFilter(request, response, (ignoredRequest, ignoredResponse) -> invoked.set(true));

    assertEquals(413, response.getStatus());
    assertTrue(response.getContentAsString().contains("REQUEST_BODY_TOO_LARGE"));
    assertFalse(invoked.get());
  }

  @Test
  void replaysAcceptedBodyToTheControllerChain() throws Exception {
    BookingRequestBodySizeFilter filter = filter(16);
    MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/booking-quotes");
    request.setContent("{\"ok\":true}".getBytes(StandardCharsets.UTF_8));
    MockHttpServletResponse response = new MockHttpServletResponse();
    AtomicBoolean bodyReplayed = new AtomicBoolean();

    filter.doFilter(
        request,
        response,
        (wrapped, ignoredResponse) ->
            bodyReplayed.set(
                new String(wrapped.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                    .equals("{\"ok\":true}")));

    assertTrue(bodyReplayed.get());
  }

  private BookingRequestBodySizeFilter filter(int maximum) {
    BookingRateLimitProperties properties =
        new BookingRateLimitProperties(
            true,
            10,
            Duration.ofMinutes(1),
            10,
            Duration.ofHours(1),
            3,
            Duration.ofHours(1),
            Duration.ofHours(2),
            100,
            maximum);
    return new BookingRequestBodySizeFilter(properties);
  }
}
