package com.gauri.demo.demo.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when file operations fail
 * 
 * Used for:
 * - File read/write errors
 * - Directory creation failures
 * - Permission denied errors
 * - Disk space issues
 * - File not found (general I/O)
 * - File corruption
 * 
 * HTTP Status: 500 INTERNAL_SERVER_ERROR
 * Error Code: FILE_OPERATION_ERROR
 */
public class FileOperationException extends AnalysisException {
    
    /**
     * Constructor with just message
     * Example: new FileOperationException("Failed to read file")
     */
    public FileOperationException(String message) {
        super(message, "FILE_OPERATION_ERROR", HttpStatus.INTERNAL_SERVER_ERROR);
    }
    
    /**
     * Constructor with message and cause
     * Example: new FileOperationException("Failed to write file", ioException)
     */
    public FileOperationException(String message, Throwable cause) {
        super(message, "FILE_OPERATION_ERROR", cause);
    }
    
    /**
     * Constructor with fileName, operation and cause
     * Example: new FileOperationException("data.csv", "upload", ioException)
     */
    public FileOperationException(String fileName, String operation, Throwable cause) {
        super(
                String.format("Failed to %s file: %s", operation, fileName),
                "FILE_OPERATION_ERROR",
                cause
        );
    }
    
    /**
     * Constructor with fileName and operation (no cause)
     * Example: new FileOperationException("data.csv", "save")
     */
    public FileOperationException(String fileName, String operation) {
        super(
                String.format("Failed to %s file: %s", operation, fileName),
                "FILE_OPERATION_ERROR",
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }
    
    /**
     * Constructor with operation, fileName and detailed reason
     * Example: new FileOperationException("save", "data.csv", "Disk space exceeded")
     */
    public FileOperationException(String operation, String fileName, String reason) {
        super(
                String.format("Failed to %s file '%s': %s", operation, fileName, reason),
                "FILE_OPERATION_ERROR",
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }
}