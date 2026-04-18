package com.gauri.demo.demo.model.dto;
 
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QueryRequest {
    private String query; // "What are total sales by region?"
    private String fileId;
    private List<String> selectedColumns; // Optional: specific columns to analyze
}