package com.gauri.demo.demo.model.dto;
 
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * Single dataset for multi-series charts
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChartDataset {
    private String label;
    private List<Object> data;
    private String backgroundColor;
    private String borderColor;
}