package com.bukovina.platform.accommodation.booking.ratelimit;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "booking.public.rate-limit")
public record BookingRateLimitProperties(
    boolean enabled,
    @Positive int quoteIpCapacity,
    @NotNull Duration quoteIpRefillPeriod,
    @Positive int submitIpCapacity,
    @NotNull Duration submitIpRefillPeriod,
    @Positive int submitEmailCapacity,
    @NotNull Duration submitEmailRefillPeriod,
    @NotNull Duration cacheTtl,
    @Positive long maxEntries,
    @Positive int maxRequestBodyBytes) {}
