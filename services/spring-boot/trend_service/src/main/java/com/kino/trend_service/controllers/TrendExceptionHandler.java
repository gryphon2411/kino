package com.kino.trend_service.controllers;

import com.kino.trend_service.service.TrendStoreUnavailableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class TrendExceptionHandler {
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleInvalidRequest(
            IllegalArgumentException exception
    ) {
        return ResponseEntity.badRequest().body(Map.of(
                "error",
                exception.getMessage()
        ));
    }

    @ExceptionHandler(TrendStoreUnavailableException.class)
    public ResponseEntity<Map<String, String>> handleStoreUnavailable(
            TrendStoreUnavailableException exception
    ) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "error",
                exception.getMessage()
        ));
    }
}
