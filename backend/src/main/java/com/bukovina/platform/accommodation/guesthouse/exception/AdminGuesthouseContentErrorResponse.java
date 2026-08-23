package com.bukovina.platform.accommodation.guesthouse.exception;

import com.bukovina.platform.accommodation.guesthouse.dto.AdminGuesthouseTranslationResponse;
import java.util.Map;

public record AdminGuesthouseContentErrorResponse(
    String code,
    Map<String, String> fieldErrors,
    AdminGuesthouseTranslationResponse currentContent) {}
