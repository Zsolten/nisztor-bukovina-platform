package com.bukovina.platform.accommodation.guesthouse.exception;

import java.util.Map;

public record AdminPricingErrorResponse(String code, Map<String, String> fieldErrors) {}
