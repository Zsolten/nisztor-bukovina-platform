package com.bukovina.platform.infrastructure.web.error;

public record ApiEndpointNotFoundResponse(int status, String code, String path) {}
