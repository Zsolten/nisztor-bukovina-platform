package com.bukovina.platform.accommodation.guesthouse.exception;

import com.bukovina.platform.accommodation.guesthouse.controller.PublicGuesthouseController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = PublicGuesthouseController.class)
public class PublicGuesthouseExceptionHandler {

  @ExceptionHandler(GuesthouseNotFoundException.class)
  ResponseEntity<Void> notFound() {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
  }
}
