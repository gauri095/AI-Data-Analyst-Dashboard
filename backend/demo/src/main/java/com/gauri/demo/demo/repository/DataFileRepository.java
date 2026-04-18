package com.gauri.demo.demo.repository;
 
import com.gauri.demo.demo.model.entity.DataFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
 
import java.util.List;
import java.util.Optional;
import java.util.UUID;
 
@Repository
public interface DataFileRepository extends JpaRepository<DataFile, UUID> {
    
    /**
     * Find all files uploaded by a specific user, ordered by latest first
     */
    List<DataFile> findByCreatedByOrderByUploadedAtDesc(String createdBy);
    
    /**
     * Find a file by ID and verify it belongs to the user
     */
    Optional<DataFile> findByIdAndCreatedBy(UUID id, String createdBy);
    
    /**
     * Count files uploaded by a user
     */
    long countByCreatedBy(String createdBy);
    
    /**
     * Find files uploaded in a specific date range
     */
    @Query("SELECT f FROM DataFile f WHERE f.createdBy = ?1 " +
           "AND f.uploadedAt >= ?2 AND f.uploadedAt <= ?3")
    List<DataFile> findByUserAndDateRange(String userId, 
                                          java.time.LocalDateTime startDate, 
                                          java.time.LocalDateTime endDate);
}