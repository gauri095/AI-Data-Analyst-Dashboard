package com.gauri.demo.demo.controller;

import com.gauri.demo.demo.model.dto.*;
import com.gauri.demo.demo.service.DataAnalysisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/analysis")
@CrossOrigin(origins = "http://localhost:5173")
@Slf4j
public class AnalysisController {
    
    @Autowired
    private DataAnalysisService analysisService;
    
    /**
     * Analyze a user query on uploaded CSV data
     * GET /api/analysis/query?fileId=xxx
     * POST body: { "query": "What are total sales by region?" }
     */
    @PostMapping("/query")
    public ResponseEntity<?> analyzeQuery(
            @RequestParam String fileId,
            @RequestBody QueryRequest request,
            @RequestParam(defaultValue = "default-user") String userId) {
        
        try {
            log.info("Analyzing query for file: {} | Query: {}", fileId, request.getQuery());
            
            // Validate input
            if (request.getQuery() == null || request.getQuery().trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Query cannot be empty"));
            }
            
            // Execute analysis
            AnalysisResponse response = analysisService.analyzeQuery(
                    request, 
                    fileId, 
                    userId
            );
            
            log.info("Analysis completed in {} ms", response.getExecutionTimeMs());
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            log.warn("Validation error: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Analysis failed", e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Analysis failed: " + e.getMessage()));
        }
    }
    
    /**
     * Advanced query with filtering and sorting
     * POST /api/analysis/query/advanced
     */
    @PostMapping("/query/advanced")
    public ResponseEntity<?> analyzeAdvancedQuery(
            @RequestBody AdvancedQueryRequest request,
            @RequestParam(defaultValue = "default-user") String userId) {
        
        try {
            log.info("Executing advanced query with {} filters", 
                    request.getFilters() != null ? request.getFilters().size() : 0);
            
            AnalysisResponse response = analysisService.analyzeAdvancedQuery(
                    request, 
                    userId
            );
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Advanced analysis failed", e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * Get cached analysis result
     * GET /api/analysis/{analysisId}
     */
    @GetMapping("/{analysisId}")
    public ResponseEntity<?> getAnalysis(
            @PathVariable UUID analysisId,
            @RequestParam(defaultValue = "default-user") String userId) {
        
        try {
            AnalysisResponse response = analysisService.getAnalysis(analysisId, userId);
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Failed to get analysis", e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * Get analysis history for a file
     * GET /api/analysis/file/{fileId}/history
     */
    @GetMapping("/file/{fileId}/history")
    public ResponseEntity<?> getFileAnalysisHistory(
            @PathVariable String fileId,
            @RequestParam(defaultValue = "default-user") String userId) {
        
        try {
            var history = analysisService.getAnalysisHistory(fileId, userId);
            return ResponseEntity.ok(Map.of("analyses", history));
            
        } catch (Exception e) {
            log.error("Failed to fetch history", e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * Export analysis result as CSV
     * GET /api/analysis/{analysisId}/export
     */
    @GetMapping("/{analysisId}/export")
    public ResponseEntity<?> exportAnalysis(
            @PathVariable UUID analysisId,
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(defaultValue = "default-user") String userId) {
        
        try {
            byte[] data = analysisService.exportAnalysis(analysisId, format, userId);
            
            return ResponseEntity.ok()
                    .header("Content-Disposition", 
                            "attachment; filename=\"analysis_" + analysisId + "." + format + "\"")
                    .body(data);
            
        } catch (Exception e) {
            log.error("Export failed", e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * Get available query templates/suggestions
     * GET /api/analysis/templates
     */
    @GetMapping("/templates")
    public ResponseEntity<?> getQueryTemplates() {
        var templates = Map.of(
            "aggregation", new String[] {
                "What is the total sum?",
                "What is the average?",
                "Count how many records",
                "What is the maximum value?"
            },
            "grouping", new String[] {
                "Show results grouped by category",
                "Break down by region",
                "Compare across different groups"
            },
            "trending", new String[] {
                "Show trend over time",
                "What changed month-to-month?",
                "Is it increasing or decreasing?"
            }
        );
        
        return ResponseEntity.ok(templates);
    }
    
    /**
     * Health check for analysis service
     * GET /api/analysis/health
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "Analysis API",
            "timestamp", System.currentTimeMillis()
        ));
    }
}