package com.bukovina.platform.integration.ratelimit;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bukovina.platform.accommodation.booking.ratelimit.BookingRateLimitExceededException;
import com.bukovina.platform.accommodation.booking.ratelimit.BookingRateLimiter;
import com.bukovina.platform.shared.ratelimit.redis.RateLimitKeyHasher;
import com.bukovina.platform.shared.ratelimit.redis.RedisTokenBucketStore;
import com.bukovina.platform.support.authentication.AdminLoginRateLimitException;
import com.bukovina.platform.support.authentication.AdminLoginRateLimiter;
import com.bukovina.platform.support.authentication.dto.AdminLoginRequest;
import com.bukovina.platform.testsupport.PostgreSqlTestContainerConfiguration;
import com.bukovina.platform.tourism.routing.ratelimit.RouteRateLimitExceededException;
import com.bukovina.platform.tourism.routing.ratelimit.StarTourRouteRateLimiter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@SpringBootTest(
    properties = {
      "DB_PASSWORD=test-password",
      "rate-limit.provider=redis",
      "rate-limit.redis.key-prefix=test:rate-limit",
      "rate-limit.redis.key-hmac-secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
      "admin.authentication.login-rate-limit.enabled=true",
      "admin.authentication.login-rate-limit.capacity=1",
      "booking.public.rate-limit.enabled=true",
      "booking.public.rate-limit.quote-ip-capacity=1",
      "booking.public.rate-limit.submit-ip-capacity=2",
      "booking.public.rate-limit.submit-email-capacity=1",
      "tourism.routing.star-tour.rate-limit.enabled=true",
      "tourism.routing.star-tour.rate-limit.global-capacity=1",
      "tourism.routing.star-tour.rate-limit.client-capacity=1"
    })
@Import(PostgreSqlTestContainerConfiguration.class)
class RedisRateLimiterIntegrationTests {
  @Container
  static final GenericContainer<?> REDIS =
      new GenericContainer<>(DockerImageName.parse("redis:7.4-alpine")).withExposedPorts(6379);

  @Autowired private AdminLoginRateLimiter adminLoginRateLimiter;
  @Autowired private BookingRateLimiter bookingRateLimiter;
  @Autowired private StarTourRouteRateLimiter starTourRouteRateLimiter;
  @Autowired private RedisTokenBucketStore store;
  @Autowired private RateLimitKeyHasher keyHasher;
  @Autowired private StringRedisTemplate redisTemplate;

  @DynamicPropertySource
  static void redisProperties(DynamicPropertyRegistry registry) {
    registry.add(
        "spring.data.redis.url",
        () -> "redis://" + REDIS.getHost() + ":" + REDIS.getMappedPort(6379));
  }

  @AfterEach
  void clearRedis() {
    redisTemplate.getConnectionFactory().getConnection().serverCommands().flushAll();
  }

  @Test
  void adminLoginLimitIsSharedAndCanBeReset() {
    AdminLoginRequest request = new AdminLoginRequest("ADMIN@EXAMPLE.COM", "secret");

    adminLoginRateLimiter.consume("192.0.2.10", request);
    assertThrows(
        AdminLoginRateLimitException.class,
        () -> adminLoginRateLimiter.consume("192.0.2.10", request));

    adminLoginRateLimiter.reset("192.0.2.10", request);
    assertDoesNotThrow(() -> adminLoginRateLimiter.consume("192.0.2.10", request));
  }

  @Test
  void starTourGlobalAndClientLimitsAreConsumedAtomically() {
    starTourRouteRateLimiter.consumeCalculation("192.0.2.20");
    assertThrows(
        RouteRateLimitExceededException.class,
        () -> starTourRouteRateLimiter.consumeCalculation("192.0.2.21"));

    store.reset(keyHasher.key("star-tour-route", "global\u0000all"));
    assertDoesNotThrow(() -> starTourRouteRateLimiter.consumeCalculation("192.0.2.21"));
  }

  @Test
  void bookingQuoteAndHashedEmailLimitsAreSharedThroughRedis() {
    bookingRateLimiter.consumeQuote("192.0.2.30");
    assertThrows(
        BookingRateLimitExceededException.class,
        () -> bookingRateLimiter.consumeQuote("192.0.2.30"));

    bookingRateLimiter.consumeSubmission("192.0.2.31", "Guest@Example.com");
    assertThrows(
        BookingRateLimitExceededException.class,
        () -> bookingRateLimiter.consumeSubmission("192.0.2.32", "guest@example.com"));
  }
}
