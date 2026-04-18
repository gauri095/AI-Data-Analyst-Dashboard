package com.gauri.demo.demo.model.dto;
 
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * Column information from CSV file
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ColumnInfo {
    private String name;
    private String type; // STRING, NUMBER, DATE, BOOLEAN, CURRENCY
    private Object sampleValue;
    private Integer nullCount;
    private Double minValue; // For numeric
    private Double maxValue; // For numeric
    private List<String> uniqueValues; // For categorical
}