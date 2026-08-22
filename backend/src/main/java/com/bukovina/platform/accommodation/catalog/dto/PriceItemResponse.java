package com.bukovina.platform.accommodation.catalog.dto;

import java.math.BigDecimal;

public record PriceItemResponse(String id, String label, BigDecimal amount, String unit) {}
