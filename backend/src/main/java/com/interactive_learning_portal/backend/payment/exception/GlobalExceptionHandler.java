package com.interactive_learning_portal.backend.payment.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler.
 * If you already have one, merge the @ExceptionHandler methods into it.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // -------------------------------------------------------
    // Payment-specific errors
    // -------------------------------------------------------

    @ExceptionHandler(PaymentException.class)
    public ResponseEntity<ErrorResponse> handlePaymentException(PaymentException ex) {
        log.error("PaymentException [{}]: {}", ex.getErrorCode(), ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of(ex.getErrorCode(), ex.getMessage()));
    }

    // -------------------------------------------------------
    // Validation errors (@Valid failures)
    // -------------------------------------------------------

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String field = ((FieldError) error).getField();
            String message = error.getDefaultMessage();
            errors.put(field, message);
        });
        log.warn("Validation failed: {}", errors);
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of("VALIDATION_ERROR", "Validation failed", errors));
    }

    // -------------------------------------------------------
    // Client disconnects / aborted responses
    // -------------------------------------------------------

    @ExceptionHandler(AsyncRequestNotUsableException.class)
    public void handleAsyncRequestAbort(AsyncRequestNotUsableException ex) {
        log.debug("Request aborted by client: {}", ex.getMessage());
    }

    // -------------------------------------------------------
    // Generic fallback
    // -------------------------------------------------------

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        log.error("Unhandled exception: {}", ex.getMessage(), ex);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("INTERNAL_ERROR", "An unexpected error occurred"));
    }

    // -------------------------------------------------------
    // ErrorResponse record
    // -------------------------------------------------------

    public record ErrorResponse(
            String errorCode,
            String message,
            Map<String, String> fieldErrors,
            LocalDateTime timestamp
    ) {
        static ErrorResponse of(String code, String message) {
            return new ErrorResponse(code, message, null, LocalDateTime.now());
        }

        static ErrorResponse of(String code, String message, Map<String, String> fieldErrors) {
            return new ErrorResponse(code, message, fieldErrors, LocalDateTime.now());
        }
    }
}
