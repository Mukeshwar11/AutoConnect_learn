package com.autoconnect.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // ==========================================
    // ✅ NEW: HANDLE ResponseStatusException (CRITICAL FIX)
    // ==========================================
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleResponseStatusException(
            ResponseStatusException ex) {

        log.warn("{} {}", ex.getStatusCode().value(), ex.getReason());

        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", ex.getStatusCode().value());
        response.put("error", ex.getStatusCode().toString());
        response.put("message", ex.getReason());

        return new ResponseEntity<>(response, ex.getStatusCode());
    }

    // ==========================================
    // GROUP 1: THE 404s (NOT FOUND)
    // ==========================================
    @ExceptionHandler({
            ResourceNotFoundException.class,
            CustomerNotFoundException.class,
            InteractionNotFoundException.class,
            InvoiceNotFoundException.class,
            LeadNotFoundException.class,
            UserNotFoundException.class
    })
    public ResponseEntity<Map<String, Object>> handleNotFoundExceptions(RuntimeException ex) {
        log.warn("404 Not Found: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // ==========================================
    // GROUP 2: THE 400s (BAD REQUEST / LOGIC ERRORS)
    // ==========================================
    @ExceptionHandler({
            InvalidClaimException.class,
            InvalidDealStatusException.class,
            InvalidInvoiceStateException.class,
            MissingSignOffException.class,
            QuoteExpiredException.class,
            WarrantyExpiredException.class,
            InventoryException.class
    })
    public ResponseEntity<Map<String, Object>> handleBadRequestExceptions(RuntimeException ex) {
        log.warn("400 Bad Request: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // ==========================================
    // GROUP 3: THE 409s (CONFLICT)
    // ==========================================
    @ExceptionHandler({
            SlotFullException.class,
            UserAlreadyExistsException.class,
            PaymentNotAllowedException.class
    })
    public ResponseEntity<Map<String, Object>> handleConflictExceptions(RuntimeException ex) {
        log.warn("409 Conflict: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    // ==========================================
    // GROUP 4: FALLBACK (TRUE 500 ERRORS ONLY)
    // ==========================================
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGlobalException(Exception ex) {
        log.error("500 Internal Server Error:", ex);
        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred on the server. Please contact support."
        );
    }

    // ==========================================
    // HELPER METHOD
    // ==========================================
    private ResponseEntity<Map<String, Object>> buildErrorResponse(
            HttpStatus status,
            String message) {

        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", status.value());
        response.put("error", status.getReasonPhrase());
        response.put("message", message);

        return new ResponseEntity<>(response, status);
    }
}
