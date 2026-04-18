package com.gauri.demo.demo.model.entity;
 
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;
import com.gauri.demo.demo.model.entity.DataFile;
/**
 * Analysis Entity - stores analysis results for caching
 */
@Entity
@Table(name = "analysis_results", indexes = {
    @Index(name = "idx_analysis_file_id", columnList = "data_file_id"),
    @Index(name = "idx_analysis_created_at", columnList = "createdAt")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Analysis {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "data_file_id", nullable = false)
    private DataFile dataFile;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String query;
    
    @Column(length = 50)
    private String queryType; // aggregation, comparison, trend, etc.
    
    /**
     * Raw analysis result data as JSON
     */
    @Column(columnDefinition = "jsonb")
    private String resultData;
    
    /**
     * Chart data as JSON (for frontend rendering)
     */
    @Column(columnDefinition = "jsonb")
    private String chartData;
    
    /**
     * AI-generated summary
     */
    @Column(columnDefinition = "TEXT")
    private String summary;
    
    private Integer executionTimeMs;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}