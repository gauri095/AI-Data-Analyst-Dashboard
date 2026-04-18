package com.gauri.demo.demo.model.dto;
 
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdvancedQueryRequest extends QueryRequest {
    private List<FilterCondition> filters;
    private String sortBy;
    private String sortOrder; // ASC, DESC
    private Integer limit; // LIMIT 100
}