package com.bukovina.platform.accommodation.booking.ratelimit;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(BookingRateLimitProperties.class)
public class BookingRateLimitConfiguration {}
