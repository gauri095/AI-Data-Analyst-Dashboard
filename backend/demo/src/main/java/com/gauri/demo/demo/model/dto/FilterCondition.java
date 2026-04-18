package com.gauri.demo.demo.model.dto;
 
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FilterCondition {
    private String column;
    private String operator; // =, >, <, >=, <=, contains, in, between
    private Object value;
    private List<Object> values; // for 'in' operator
}