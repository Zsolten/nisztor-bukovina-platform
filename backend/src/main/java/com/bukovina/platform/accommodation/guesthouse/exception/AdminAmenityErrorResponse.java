package com.bukovina.platform.accommodation.guesthouse.exception;

import java.util.Map;

public record AdminAmenityErrorResponse(String code, Map<String, String> fieldErrors) {}
