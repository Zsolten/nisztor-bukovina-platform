package com.bukovina.platform.accommodation.guesthouse.exception;

import java.util.Map;

public class AdminAmenityException extends RuntimeException {

  private final String code;
  private final Map<String, String> fieldErrors;

  public AdminAmenityException(String code) {
    this(code, Map.of());
  }

  public AdminAmenityException(String code, String field, String error) {
    this(code, Map.of(field, error));
  }

  private AdminAmenityException(String code, Map<String, String> fieldErrors) {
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
