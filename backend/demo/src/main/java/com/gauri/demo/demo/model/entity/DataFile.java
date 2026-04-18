package com.gauri.demo.demo.model.entity;
 
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;
 
// ========== ENTITIES ==========
 
/**
 * DataFile Entity - represents uploaded CSV file
 */
@Entity
@Table(name = "data_files")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataFile {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(nullable = false)
    private String filename;
    
    @Column(nullable = false)
    private String originalFilename;
    
    @Column(length = 1000)
    private String filePath;
    
    private Long fileSize;
    
    private Integer rowCount;
    
    private Integer columnCount;
    
    /**
     * JSON string containing column metadata
     * Format: [{"name": "Sales", "type": "NUMBER", "sampleValue": "1500"}, ...]
     */
    @Column(columnDefinition = "jsonb")
    private String columnsInfo;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime uploadedAt;
    
    @Column(nullable = false)
    private String createdBy;
    
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        uploadedAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}