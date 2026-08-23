package com.bukovina.platform.accommodation.guesthouse.exception;

public class GuesthouseNotFoundException extends RuntimeException {

  public GuesthouseNotFoundException(String slug) {
    super("Active guesthouse not found: " + slug);
  }
}
