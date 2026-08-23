package com.bukovina.platform.support.authentication.ratelimit;

import com.bukovina.platform.support.authentication.dto.AdminLoginRequest;
import java.util.Locale;

public final class AdminLoginRateLimitKey {
  private static final String UNKNOWN_CLIENT = "unknown";
  private static final String INVALID_EMAIL = "invalid-email";

  private AdminLoginRateLimitKey() {}

  public static String from(String clientIp, AdminLoginRequest request) {
    String email = request == null ? null : request.email();
    return normalizedClientIp(clientIp) + "\u0000" + normalizedEmail(email);
  }

  private static String normalizedClientIp(String value) {
    return value == null || value.isBlank() ? UNKNOWN_CLIENT : value;
  }

  private static String normalizedEmail(String value) {
    if (value == null) {
      return INVALID_EMAIL;
    }
    String normalized = value.strip().toLowerCase(Locale.ROOT);
    return normalized.isEmpty() || normalized.length() > 320 ? INVALID_EMAIL : normalized;
  }
}
