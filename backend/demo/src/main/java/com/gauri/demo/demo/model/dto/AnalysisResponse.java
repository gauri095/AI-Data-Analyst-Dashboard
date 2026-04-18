package com.gauri.demo.demo.model.dto;
 
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * Main analysis response sent to frontend
 * Contains: charts, summary, interpretation, metadata
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisResponse {
    private UUID analysisId;
    
    @JsonProperty("query")
    private String originalQuery;
    
    private QueryInterpretation interpretation;
    
    @JsonProperty("chartData")
    private ChartData chartData;
    
    @JsonProperty("summary")
    private String aiSummary; // AI-generated insight
    
    @JsonProperty("tableData")
    private List<Map<String, Object>> tableData; // Raw data
    
    private Map<String, Object> metadata; // Additional info
    
    private long executionTimeMs;
    
    private LocalDateTime createdAt;
}