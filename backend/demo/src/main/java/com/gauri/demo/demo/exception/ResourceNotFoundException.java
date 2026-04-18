package com.gauri.demo.demo.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when a resource is not found
 * 
 * Used for:
 * - File not found
 * - User not found
 * - Record not found
 * - Resource doesn't exist
 * 
 * HTTP Status: 404 NOT_FOUND
 * Error Code: RESOURCE_NOT_FOUND
 */
public class ResourceNotFoundException extends AnalysisException {
    
    /**
     * Constructor with resource name and identifier
     * Example: new ResourceNotFoundException("File", "550e8400-e29b-41d4-a716-446655440000")
     */
    public ResourceNotFoundException(String resourceName, String identifier) {
        super(
                String.format("%s not found: %s", resourceName, identifier),
                "RESOURCE_NOT_FOUND",
                HttpStatus.NOT_FOUND
        );
    }
    
    /**
     * Constructor with just message
     * Example: new ResourceNotFoundException("File not found")
     */
    public ResourceNotFoundException(String message) {
        super(message, "RESOURCE_NOT_FOUND", HttpStatus.NOT_FOUND);
    }
    
    /**
     * Constructor with message and cause
     * Example: new ResourceNotFoundException("File not found", cause)
     */
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, "RESOURCE_NOT_FOUND", cause);
    }
}