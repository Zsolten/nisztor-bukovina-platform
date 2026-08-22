package com.bukovina.platform.tourism.routing.config;

import com.bukovina.platform.tourism.routing.ratelimit.StarTourRouteRateLimitProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({
  GoogleRoutesProperties.class,
  TourismRouteBaseProperties.class,
  StarTourRouteCalculationProperties.class,
  StarTourRouteRateLimitProperties.class
})
class RoutingConfiguration {}
