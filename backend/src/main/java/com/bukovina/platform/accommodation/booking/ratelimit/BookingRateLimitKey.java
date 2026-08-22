package com.bukovina.platform.accommodation.booking.ratelimit;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;

public final class BookingRateLimitKey {

  private static final String UNKNOWN_CLIENT = "unknown";
  private static final String INVALID_EMAIL = "invalid-email";

  private BookingRateLimitKey() {}

  public static String quoteIp(String clientIp) {
    return "quote-ip\u0000" + normalizedClientIp(clientIp);
  }

  public static String submitIp(String clientIp) {
    return "submit-ip\u0000" + normalizedClientIp(clientIp);
  }

  public static String submitEmail(String email) {
    return "submit-email\u0000" + sha256(normalizedEmail(email));
  }

  private static String normalizedClientIp(String value) {
    return value == null || value.isBlank() ? UNKNOWN_CLIENT : value.strip();
  }

  private static String normalizedEmail(String value) {
    if (value == null) {
      return INVALID_EMAIL;
    }
    String normalized = value.strip().toLowerCase(Locale.ROOT);
    return normalized.isEmpty() || normalized.length() > 320 ? INVALID_EMAIL : normalized;
  }

  private static String sha256(String value) {
    try {
      return HexFormat.of()
          .formatHex(
              MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException exception) {
      throw new IllegalStateException("BOOKING_RATE_LIMIT_KEY_HASHING_FAILED", exception);
    }
  }
}
