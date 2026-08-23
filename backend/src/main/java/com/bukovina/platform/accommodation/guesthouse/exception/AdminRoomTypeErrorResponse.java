package com.bukovina.platform.accommodation.guesthouse.exception;

import java.util.Map;

public record AdminRoomTypeErrorResponse(String code, Map<String, String> fieldErrors) {}
