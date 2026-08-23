package com.bukovina.platform.infrastructure.ratelimit.redis;

import com.bukovina.platform.infrastructure.ratelimit.config.RateLimitProperties;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "rate-limit", name = "provider", havingValue = "redis")
public class RateLimitKeyHasher {
  private static final String HMAC_ALGORITHM = "HmacSHA256";
  private final String keyPrefix;
  private final SecretKeySpec secretKey;

  public RateLimitKeyHasher(RateLimitProperties properties) {
    keyPrefix = properties.redis().keyPrefix();
    secretKey =
        new SecretKeySpec(
            Base64.getDecoder().decode(properties.redis().keyHmacSecret()), HMAC_ALGORITHM);
  }

  public String key(String namespace, String rawValue) {
    String normalizedNamespace = namespace.replaceAll("[^a-zA-Z0-9_-]", "-");
    return keyPrefix
        + ":{"
        + normalizedNamespace
        + "}:"
        + digest(normalizedNamespace + "\u0000" + rawValue);
  }

  private String digest(String value) {
    try {
      Mac mac = Mac.getInstance(HMAC_ALGORITHM);
      mac.init(secretKey);
      return Base64.getUrlEncoder()
          .withoutPadding()
          .encodeToString(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException | InvalidKeyException exception) {
      throw new IllegalStateException("RATE_LIMIT_KEY_HASHING_FAILED", exception);
    }
  }
}
