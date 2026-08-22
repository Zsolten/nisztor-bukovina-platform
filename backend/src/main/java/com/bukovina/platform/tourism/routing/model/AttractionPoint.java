package com.bukovina.platform.tourism.routing.model;

import java.math.BigDecimal;
import java.util.UUID;

public record AttractionPoint(UUID id, BigDecimal latitude, BigDecimal longitude) {}
