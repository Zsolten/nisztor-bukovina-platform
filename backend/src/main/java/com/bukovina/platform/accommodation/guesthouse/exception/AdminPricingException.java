package com.bukovina.platform.accommodation.guesthouse.exception;

import java.util.Map;

public class AdminPricingException extends RuntimeException {

  private final String code;
  private final Map<String, String> fieldErrors;

  public AdminPricingException(String code) {
    this(code, Map.of());
  }

  public AdminPricingException(String code, String field, String error) {
    this(code, Map.of(field, error));
  }

  private AdminPricingException(String code, Map<String, String> fieldErrors) {
    super(code);
    this.code = code;
    this.fieldErrors = Map.copyOf(fieldErrors);
  }

  public String getCode() {
    return code;
  }

  public Map<String, String> getFieldErrors() {
    return fieldErrors;
  }
}
