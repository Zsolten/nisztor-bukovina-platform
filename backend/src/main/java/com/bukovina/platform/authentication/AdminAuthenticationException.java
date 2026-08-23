package com.bukovina.platform.authentication;

public class AdminAuthenticationException extends RuntimeException {

  public AdminAuthenticationException() {
    super("Invalid administrator credentials");
  }
}
