package com.gauri.demo.demo.model.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisSummary {
    private UUID analysisId;
    private String query;
    private String queryType;
    private LocalDateTime createdAt;
    private long executionTimeMs;
    private String chartType;
} 
    

