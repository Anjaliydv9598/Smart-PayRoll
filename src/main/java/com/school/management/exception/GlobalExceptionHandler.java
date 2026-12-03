package com.school.management.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Duplicate holiday
    @ExceptionHandler(HolidayAlreadyExistsException.class)
    public ResponseEntity<Object> handleHolidayAlreadyExists(
            HolidayAlreadyExistsException ex) {

        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), "Holiday already exists");
    }

    // Holiday ID not found
    @ExceptionHandler(HolidayNotFoundException.class)
    public ResponseEntity<Object> handleHolidayNotFound(
            HolidayNotFoundException ex) {

        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), "Holiday not found");
    }

    // Student not found
    @ExceptionHandler(StudentNotFoundException.class)
    public ResponseEntity<Object> handleStudentNotFound(
            StudentNotFoundException ex) {

        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), "Student not found");
    }

    // Invalid login credentials
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Object> handleBadCredentials(
            BadCredentialsException ex) {

        return buildResponse(HttpStatus.UNAUTHORIZED, ex.getMessage(), "Invalid credentials");
    }

    // Inactive or disabled account
    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<Object> handleDisabledAccount(
            DisabledException ex) {

        return buildResponse(HttpStatus.FORBIDDEN, ex.getMessage(), "Account is disabled");
    }

    // Forbidden role / resource access
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> handleAccessDenied(
            AccessDeniedException ex) {

        return buildResponse(HttpStatus.FORBIDDEN, ex.getMessage(), "Access denied");
    }

    // Business rule & password validation errors
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<Object> handleBadRequest(
            RuntimeException ex) {

        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), "Invalid request");
    }

    // Validation errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleValidationErrors(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.put(
                                error.getField(),
                                error.getDefaultMessage()
                        )
                );

        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("message", "Validation failed");
        response.put("errors", errors);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    // Fallback for unexpected server errors
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleGeneralException(
            Exception ex) {

        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), "An unexpected error occurred");
    }

    private ResponseEntity<Object> buildResponse(
            HttpStatus status,
            String rawMessage,
            String fallbackMessage) {

        String safeMessage = (rawMessage != null && !rawMessage.isBlank())
                ? rawMessage
                : fallbackMessage;

        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", status.value());
        response.put("message", safeMessage);

        return ResponseEntity
                .status(status)
                .body(response);
    }
}