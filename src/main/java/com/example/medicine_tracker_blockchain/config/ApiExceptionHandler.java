package com.example.medicine_tracker_blockchain.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

public class ApiExceptionHandler {
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handle(ResponseStatusException ex) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
        Map<String, Object> body = Map.of(
                "status", status.value(),
                "title", status.getReasonPhrase(),
                "detail", ex.getReason() == null ? "" : ex.getReason());
        return ResponseEntity.status(status).body(body);
    }
}
