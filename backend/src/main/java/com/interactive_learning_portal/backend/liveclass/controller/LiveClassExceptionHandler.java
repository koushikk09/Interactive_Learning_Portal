/**
 * Author: B Tejaswini
 * Description: Handles exception responses for liveclass APIs.
 */

package com.interactive_learning_portal.backend.liveclass.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice(basePackages = "com.interactive_learning_portal.backend.liveclass")
// Feature: Liveclass module component
public class LiveClassExceptionHandler {

// Section: Fields and dependencies

/**
 * Purpose: Handles API endpoint for liveclass feature.
 * Inputs: NoSuchElementException ex
 * Output: ResponseEntity<Map<String, Object>>
 */
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(NoSuchElementException ex) {
        return buildResponse(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

/**
 * Purpose: Handles API endpoint for liveclass feature.
 * Inputs: SecurityException ex
 * Output: ResponseEntity<Map<String, Object>>
 */
    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<Map<String, Object>> handleForbidden(SecurityException ex) {
        return buildResponse(ex.getMessage(), HttpStatus.FORBIDDEN);
    }

/**
 * Purpose: Handles API endpoint for liveclass feature.
 * Inputs: RuntimeException ex
 * Output: ResponseEntity<Map<String, Object>>
 */
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<Map<String, Object>> handleBadRequest(RuntimeException ex) {
        return buildResponse(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

/**
 * Purpose: Handles API endpoint for liveclass feature.
 * Inputs: MethodArgumentNotValidException ex
 * Output: ResponseEntity<Map<String, Object>>
 */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        StringBuilder message = new StringBuilder("Validation failed");
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            message.append(" [")
                    .append(fieldError.getField())
                    .append(": ")
                    .append(fieldError.getDefaultMessage())
                    .append("]");
        }
        return buildResponse(message.toString(), HttpStatus.BAD_REQUEST);
    }

/**
 * Purpose: Handles API endpoint for liveclass feature.
 * Inputs: DataIntegrityViolationException ex
 * Output: ResponseEntity<Map<String, Object>>
 */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrity(DataIntegrityViolationException ex) {
        String message = ex.getMostSpecificCause() != null
                ? ex.getMostSpecificCause().getMessage()
                : "Invalid database operation";
        return buildResponse(message, HttpStatus.BAD_REQUEST);
    }

/**
 * Purpose: Handles API endpoint for liveclass feature.
 * Inputs: HttpMessageNotReadableException ex
 * Output: ResponseEntity<Map<String, Object>>
 */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadableBody(HttpMessageNotReadableException ex) {
        return buildResponse("Invalid request body. Check date/time format for scheduledTime.", HttpStatus.BAD_REQUEST);
    }

/**
 * Purpose: Handles API endpoint for liveclass feature.
 * Inputs: ResponseStatusException ex
 * Output: ResponseEntity<Map<String, Object>>
 */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleResponseStatus(ResponseStatusException ex) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
        String message = ex.getReason() != null ? ex.getReason() : status.getReasonPhrase();
        return buildResponse(message, status);
    }

/**
 * Purpose: Handles API endpoint for liveclass feature.
 * Inputs: Exception ex
 * Output: ResponseEntity<Map<String, Object>>
 */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
        return buildResponse("Internal server error", HttpStatus.INTERNAL_SERVER_ERROR);
    }

/**
 * Purpose: Handles API endpoint for liveclass feature.
 * Inputs: String message, HttpStatus status
 * Output: ResponseEntity<Map<String, Object>>
 */
    private ResponseEntity<Map<String, Object>> buildResponse(String message, HttpStatus status) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return new ResponseEntity<>(body, status);
    }
}

