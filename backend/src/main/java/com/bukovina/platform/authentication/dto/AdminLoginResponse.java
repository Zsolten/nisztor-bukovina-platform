package com.bukovina.platform.authentication.dto;

import java.time.Instant;

public record AdminLoginResponse(String accessToken, String tokenType, Instant expiresAt) {}
