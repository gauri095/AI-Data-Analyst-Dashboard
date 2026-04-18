package com.gauri.demo.demo.model.dto;
 
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * Chart data in format ready for Recharts
 * Different types: bar, line, pie, number, table
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChartData {
    
    @JsonProperty("type")
    private String type; // bar, line, pie, number, scatter
    
    @JsonProperty("title")
    private String title; // Chart title
    
    @JsonProperty("labels")
    private List<String> labels; // X-axis labels
    
    @JsonProperty("datasets")
    private List<ChartDataset> datasets; // For multi-series charts
    
    @JsonProperty("data")
    private List<Object> data; // Y-axis values (for single series)
    
    @JsonProperty("value")
    private Object value; // For number type charts
    
    @JsonProperty("unit")
    private String unit; // "$", "%", "items", etc.
    
    @JsonProperty("xAxisLabel")
    private String xAxisLabel;
    
    @JsonProperty("yAxisLabel")
    private String yAxisLabel;
}