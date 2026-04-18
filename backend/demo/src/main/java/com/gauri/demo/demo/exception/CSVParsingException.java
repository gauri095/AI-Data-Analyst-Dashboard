package com.gauri.demo.demo.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when CSV parsing fails
 * 
 * Used for:
 * - Invalid CSV format
 * - Missing/corrupted headers
 * - Inconsistent column counts
 * - Encoding issues
 * - Empty CSV files
 * 
 * HTTP Status: 400 BAD_REQUEST
 * Error Code: CSV_PARSING_ERROR
 */
public class CSVParsingException extends AnalysisException {
    
    /**
     * Constructor with just message
     * Example: new CSVParsingException("Invalid CSV format")
     */
    public CSVParsingException(String message) {
        super(message, "CSV_PARSING_ERROR", HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Constructor with fileName and reason
     * Example: new CSVParsingException("data.csv", "Invalid column headers")
     */
    public CSVParsingException(String fileName, String reason) {
        super(
                String.format("Failed to parse CSV file '%s': %s", fileName, reason),
                "CSV_PARSING_ERROR",
                HttpStatus.BAD_REQUEST
        );
    }
    
    /**
     * Constructor with message and cause
     * Example: new CSVParsingException("Failed to parse CSV", ioException)
     */
    public CSVParsingException(String message, Throwable cause) {
        super(message, "CSV_PARSING_ERROR", cause);
    }
    
    /**
     * Constructor with fileName, reason and cause
     * Example: new CSVParsingException("data.csv", "IO error", ioException)
     */
    public CSVParsingException(String fileName, String reason, Throwable cause) {
        super(
                String.format("Failed to parse CSV file '%s': %s", fileName, reason),
                "CSV_PARSING_ERROR",
                cause
        );
    }
}