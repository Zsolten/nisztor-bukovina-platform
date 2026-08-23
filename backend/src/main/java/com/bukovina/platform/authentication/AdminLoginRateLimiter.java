package com.bukovina.platform.authentication;

import com.bukovina.platform.authentication.dto.AdminLoginRequest;

public interface AdminLoginRateLimiter {
  void consume(String clientIp, AdminLoginRequest request);

  void reset(String clientIp, AdminLoginRequest request);
}
