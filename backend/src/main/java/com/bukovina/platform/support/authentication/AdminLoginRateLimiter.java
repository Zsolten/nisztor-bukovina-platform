package com.bukovina.platform.support.authentication;

import com.bukovina.platform.support.authentication.dto.AdminLoginRequest;

public interface AdminLoginRateLimiter {
  void consume(String clientIp, AdminLoginRequest request);

  void reset(String clientIp, AdminLoginRequest request);
}
