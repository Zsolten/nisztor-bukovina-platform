package com.bukovina.platform.infrastructure.ratelimit.config;

import java.util.Base64;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rate-limit")
public record RateLimitProperties(Provider provider, RedisSettings redis) {

  public RateLimitProperties {
    provider = provider == null ? Provider.IN_MEMORY : provider;
    redis = redis == null ? new RedisSettings("bukovina:rate-limit", "", false) : redis;
    if (provider == Provider.REDIS) {
      validateSecret(redis.keyHmacSecret());
    }
  }

  private static void validateSecret(String encodedSecret) {
    try {
      byte[] decoded = Base64.getDecoder().decode(encodedSecret == null ? "" : encodedSecret);
      if (decoded.length < 32) {
        throw new IllegalArgumentException(
            "RATE_LIMIT_REDIS_KEY_HMAC_SECRET must decode to at least 32 bytes");
      }
    } catch (IllegalArgumentException exception) {
      throw new IllegalArgumentException(
          "RATE_LIMIT_REDIS_KEY_HMAC_SECRET must be a Base64-encoded secret of at least 32 bytes",
          exception);
    }
  }

  public enum Provider {
    IN_MEMORY,
    REDIS
  }

  public record RedisSettings(String keyPrefix, String keyHmacSecret, boolean failOpen) {
    public RedisSettings {
      keyPrefix =
          keyPrefix == null || keyPrefix.isBlank()
              ? "bukovina:rate-limit"
              : keyPrefix.strip().replaceAll(":+$", "");
    }
  }
}
