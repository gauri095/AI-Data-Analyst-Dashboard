package com.gauri.demo.demo.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown for input validation failures
 * 
 * Used for:
 * - Empty fields
 * - Invalid data types
 * - Invalid file extensions
 * - File size exceeds limit
 * - Missing required fields
 * - Invalid format
 * - Null objects
 * 
 * HTTP Status: 400 BAD_REQUEST
 * Error Code: VALIDATION_ERROR
 */
public class ValidationException extends AnalysisException {
    
    /**
     * Constructor with just message
     * Example: new ValidationException("File cannot be empty")
     */
    public ValidationException(String message) {
        super(message, "VALIDATION_ERROR", HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Constructor with fieldName and reason
     * Example: new ValidationException("file", "File must be CSV format")
     */
    public ValidationException(String fieldName, String reason) {
        super(
                String.format("Validation failed for '%s': %s", fieldName, reason),
                "VALIDATION_ERROR",
                HttpStatus.BAD_REQUEST
        );
    }
    
    /**
     * Constructor with fieldName, reason and actual value
     * Example: new ValidationException("age", "must be > 0", "-5")
     */
    public ValidationException(String fieldName, String reason, Object actualValue) {
        super(
                String.format("Validation failed for '%s': %s (received: %s)", 
                        fieldName, reason, actualValue),
                "VALIDATION_ERROR",
                HttpStatus.BAD_REQUEST
        );
    }
    
    /**
     * Constructor with message and cause
     * Example: new ValidationException("Invalid input format", parseException)
     */
    public ValidationException(String message, Throwable cause) {
        super(message, "VALIDATION_ERROR", cause);
    }
}