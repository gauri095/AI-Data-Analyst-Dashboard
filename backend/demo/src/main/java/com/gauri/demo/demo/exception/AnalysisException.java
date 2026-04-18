package com.gauri.demo.demo.exception;

import org.springframework.http.HttpStatus;

/**
 * Custom exception for analysis-related errors
 */
public class AnalysisException extends RuntimeException {
    private String errorCode;
    private HttpStatus statusCode;

    public AnalysisException(String message) {
        super(message);
        this.errorCode = "ANALYSIS_ERROR";
        this.statusCode = HttpStatus.INTERNAL_SERVER_ERROR;
    }

    public AnalysisException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
        this.statusCode = HttpStatus.INTERNAL_SERVER_ERROR;
    }

    public AnalysisException(String message, String errorCode, HttpStatus statusCode) {
        super(message);
        this.errorCode = errorCode;
        this.statusCode = statusCode;
    }

    public AnalysisException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "ANALYSIS_ERROR";
        this.statusCode = HttpStatus.INTERNAL_SERVER_ERROR;
    }

    public AnalysisException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.statusCode = HttpStatus.INTERNAL_SERVER_ERROR;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public HttpStatus getStatusCode() {
        return statusCode;
    }
}
