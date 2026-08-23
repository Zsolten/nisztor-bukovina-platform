package com.bukovina.platform.accommodation.guesthouse.exception;

import java.util.Map;

public class AdminRoomTypeException extends RuntimeException {

  private final String code;
  private final Map<String, String> fieldErrors;

  public AdminRoomTypeException(String code) {
    this(code, Map.of());
  }

  public AdminRoomTypeException(String code, String field, String error) {
    this(code, Map.of(field, error));
  }

  private AdminRoomTypeException(String code, Map<String, String> fieldErrors) {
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
