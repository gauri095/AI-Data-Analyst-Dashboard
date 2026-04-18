package com.gauri.demo.demo.model.dto;
 
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonProperty;
/**
 * How Claude interpreted the user's query
 * Helps frontend understand what analysis was performed
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QueryInterpretation {
    
    @JsonProperty("queryType")
    private String queryType; // aggregation, comparison, trend, distribution, filtering
    
    @JsonProperty("operation")
    private String operation; // sum, avg, count, group_by, filter, sort
    
    @JsonProperty("targetColumns")
    private List<String> targetColumns; // Columns to analyze
    
    @JsonProperty("aggregateFunction")
    private String aggregateFunction; // SUM, AVG, COUNT, MIN, MAX, STDDEV
    
    @JsonProperty("groupByColumn")
    private String groupByColumn; // Column to group by (nullable)
    
    @JsonProperty("filterCondition")
    private String filterCondition; // SQL-like filter (nullable)
    
    @JsonProperty("sortByColumn")
    private String sortByColumn; // Column to sort by
    
    @JsonProperty("confidence")
    private double confidence; // 0.0 - 1.0, how confident Claude is
    
    @JsonProperty("alternativeInterpretations")
    private List<String> alternativeInterpretations; // Other ways to interpret query
}