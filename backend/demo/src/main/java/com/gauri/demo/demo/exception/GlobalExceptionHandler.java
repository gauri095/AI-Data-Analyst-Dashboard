package com.gauri.demo.demo.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.NoHandlerFoundException;

import jakarta.servlet.http.HttpServletRequest;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Global Exception Handler for the application
 * Handles all exceptions and returns standardized error responses
 * 
 * Error Response Format:
 * {
 *   "errorId": "unique-error-id",
 *   "code": "ERROR_CODE",
 *   "message": "Human readable message",
 *   "details": "Additional context (nullable)",
 *   "timestamp": "2024-01-15T10:30:45",
 *   "path": "/api/endpoint",
 *   "status": 400
 * }
 */
@RestControllerAdvice
@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    /**
     * Handle validation errors - IllegalArgumentException
     * Status: 400 BAD_REQUEST
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(
            IllegalArgumentException e,
            HttpServletRequest request) {
        
        log.warn("Validation error: {}", e.getMessage());
        
        return buildErrorResponse(
                e,
                "VALIDATION_ERROR",
                e.getMessage(),
                HttpStatus.BAD_REQUEST,
                request
        );
    }
    
    /**
     * Handle file not found exceptions
     * Status: 404 NOT_FOUND
     */
    @ExceptionHandler(FileNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleFileNotFound(
            FileNotFoundException e,
            HttpServletRequest request) {
        
        log.warn("File not found: {}", e.getMessage());
        
        return buildErrorResponse(
                e,
                "FILE_NOT_FOUND",
                "The requested file was not found",
                HttpStatus.NOT_FOUND,
                request
        );
    }
    
    /**
     * Handle file size exceeded exceptions
     * Status: 413 PAYLOAD_TOO_LARGE
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, Object>> handleMaxUploadSizeExceeded(
            MaxUploadSizeExceededException e,
            HttpServletRequest request) {
        
        log.warn("File size exceeded: {}", e.getMessage());
        
        return buildErrorResponse(
                e,
                "FILE_TOO_LARGE",
                "File size exceeds maximum allowed size (10MB)",
                HttpStatus.BAD_REQUEST,
                request
        );
    }
    
    /**
     * Handle general IO exceptions
     * Status: 500 INTERNAL_SERVER_ERROR
     */
    @ExceptionHandler(IOException.class)
    public ResponseEntity<Map<String, Object>> handleIOException(
            IOException e,
            HttpServletRequest request) {
        
        log.error("IO error occurred", e);
        
        return buildErrorResponse(
                e,
                "IO_ERROR",
                "An error occurred while processing the file",
                HttpStatus.INTERNAL_SERVER_ERROR,
                request
        );
    }
    
    /**
     * Handle custom analysis exceptions
     * Status: 400 BAD_REQUEST or 500 INTERNAL_SERVER_ERROR
     */
    @ExceptionHandler(AnalysisException.class)
    public ResponseEntity<Map<String, Object>> handleAnalysisException(
            AnalysisException e,
            HttpServletRequest request) {
        
        log.error("Analysis error: {}", e.getMessage());
        
        HttpStatus status = e.getStatusCode() != null 
                ? e.getStatusCode() 
                : HttpStatus.INTERNAL_SERVER_ERROR;
        
        return buildErrorResponse(
                e,
                e.getErrorCode(),
                e.getMessage(),
                status,
                request
        );
    }
    
    /**
     * Handle resource not found (404)
     * Status: 404 NOT_FOUND
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNoHandlerFound(
            NoHandlerFoundException e,
            HttpServletRequest request) {
        
        log.warn("Endpoint not found: {}", e.getRequestURL());
        
        return buildErrorResponse(
                e,
                "ENDPOINT_NOT_FOUND",
                "The requested endpoint does not exist",
                HttpStatus.NOT_FOUND,
                request
        );
    }
    
    /**
     * Handle resource already exists exceptions
     * Status: 409 CONFLICT
     */
    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleResourceAlreadyExists(
            ResourceAlreadyExistsException e,
            HttpServletRequest request) {
        
        log.warn("Resource already exists: {}", e.getMessage());
        
        return buildErrorResponse(
                e,
                "RESOURCE_ALREADY_EXISTS",
                e.getMessage(),
                HttpStatus.CONFLICT,
                request
        );
    }
    
    /**
     * Handle unauthorized access
     * Status: 401 UNAUTHORIZED
     */
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<Map<String, Object>> handleUnauthorized(
            UnauthorizedException e,
            HttpServletRequest request) {
        
        log.warn("Unauthorized access attempt: {}", e.getMessage());
        
        return buildErrorResponse(
                e,
                "UNAUTHORIZED",
                "You are not authorized to perform this action",
                HttpStatus.UNAUTHORIZED,
                request
        );
    }
    
    /**
     * Handle forbidden access
     * Status: 403 FORBIDDEN
     */
    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<Map<String, Object>> handleForbidden(
            ForbiddenException e,
            HttpServletRequest request) {
        
        log.warn("Forbidden access attempt: {}", e.getMessage());
        
        return buildErrorResponse(
                e,
                "FORBIDDEN",
                "You do not have permission to access this resource",
                HttpStatus.FORBIDDEN,
                request
        );
    }
    
    /**
     * Handle all other exceptions (catch-all)
     * Status: 500 INTERNAL_SERVER_ERROR
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(
            Exception e,
            HttpServletRequest request) {
        
        log.error("Unexpected error occurred", e);
        
        // Log full stack trace in debug mode
        if (log.isDebugEnabled()) {
            log.debug("Stack trace:", e);
        }
        
        return buildErrorResponse(
                e,
                "INTERNAL_ERROR",
                "An unexpected error occurred. Please contact support.",
                HttpStatus.INTERNAL_SERVER_ERROR,
                request
        );
    }
    
    /**
     * Build standardized error response
     */
    private ResponseEntity<Map<String, Object>> buildErrorResponse(
            Exception exception,
            String errorCode,
            String message,
            HttpStatus status,
            HttpServletRequest request) {
        
        String errorId = UUID.randomUUID().toString();
        
        Map<String, Object> body = new HashMap<>();
        body.put("errorId", errorId);
        body.put("code", errorCode);
        body.put("message", message);
        body.put("details", exception.toString());
        body.put("timestamp", LocalDateTime.now());
        body.put("path", request.getRequestURI());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        
        // Add request method and method
        body.put("method", request.getMethod());
        
        log.error("Error Response - ID: {}, Code: {}, Status: {}", 
                errorId, errorCode, status.value());
        
        return new ResponseEntity<>(body, status);
    }
    
    /**
     * Alternative version without HttpServletRequest (for WebRequest)
     */
    private ResponseEntity<Map<String, Object>> buildErrorResponse(
            Exception exception,
            String errorCode,
            String message,
            HttpStatus status,
            String path) {
        
        String errorId = UUID.randomUUID().toString();
        
        Map<String, Object> body = new HashMap<>();
        body.put("errorId", errorId);
        body.put("code", errorCode);
        body.put("message", message);
        body.put("details", exception.toString());
        body.put("timestamp", LocalDateTime.now());
        body.put("path", path);
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        
        log.error("Error Response - ID: {}, Code: {}, Status: {}", 
                errorId, errorCode, status.value());
        
        return new ResponseEntity<>(body, status);
    }
}