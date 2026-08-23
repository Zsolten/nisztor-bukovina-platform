package com.bukovina.platform.accommodation.guesthouse.dto;

import java.math.BigDecimal;

public record AdminPriceItemResponse(String code, String label, BigDecimal amount, String unit) {}
