package com.example.detox.common;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
class ApiErrors {
    record Failure(String message) {}

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Failure> handle(ResponseStatusException error) {
        return ResponseEntity.status(error.getStatusCode()).body(new Failure(error.getReason()));
    }
}
