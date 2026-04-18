package com.gauri.demo.demo.model.dto;
 
import java.util.List;
import java.util.UUID;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * File upload response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UploadResponse {
    private UUID fileId;
    private String filename;
    private Integer rowCount;
    private Integer columnCount;
    private List<ColumnInfo> columns;
    private LocalDateTime uploadedAt;
    private String message;
}

// @Data
// @NoArgsConstructor
// @AllArgsConstructor
// public class ColumnInfo {
//     private String name;
//     private String type; // STRING, NUMBER, DATE, BOOLEAN
//     private Object sampleValue;
// }