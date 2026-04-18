package com.gauri.demo.demo.repository;
 
import com.gauri.demo.demo.model.entity.Analysis;
import com.gauri.demo.demo.model.entity.DataFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
 
import java.util.List;
import java.util.Optional;
import java.util.UUID;
 
@Repository
public interface AnalysisRepository extends JpaRepository<Analysis, UUID> {
    
    /**
     * Find all analyses for a specific file, ordered by latest first
     */
    List<Analysis> findByDataFileOrderByCreatedAtDesc(DataFile dataFile);
    
    /**
     * Find analyses by file ID
     */
    @Query("SELECT a FROM Analysis a WHERE a.dataFile.id = ?1 ORDER BY a.createdAt DESC")
    List<Analysis> findByFileId(UUID fileId);
    
    /**
     * Find analyses for a user's file
     */
    @Query("SELECT a FROM Analysis a " +
           "WHERE a.dataFile.id = ?1 AND a.dataFile.createdBy = ?2 " +
           "ORDER BY a.createdAt DESC")
    List<Analysis> findByFileIdAndUser(UUID fileId, String userId);
    
    /**
     * Find a specific analysis and verify access
     */
    @Query("SELECT a FROM Analysis a " +
           "WHERE a.id = ?1 AND a.dataFile.createdBy = ?2")
    Optional<Analysis> findByIdAndUser(UUID id, String userId);
    
    /**
     * Get most recent analysis for a file
     */
    @Query("SELECT a FROM Analysis a " +
           "WHERE a.dataFile.id = ?1 " +
           "ORDER BY a.createdAt DESC LIMIT 1")
    Optional<Analysis> findMostRecent(UUID fileId);
    
    /**
     * Count analyses by type for a file
     */
    @Query("SELECT COUNT(a) FROM Analysis a " +
           "WHERE a.dataFile.id = ?1 AND a.queryType = ?2")
    long countByFileAndType(UUID fileId, String queryType);
    
    /**
     * Find analyses created within a time range
     */
    @Query("SELECT a FROM Analysis a " +
           "WHERE a.dataFile.createdBy = ?1 " +
           "AND a.createdAt >= ?2 AND a.createdAt <= ?3 " +
           "ORDER BY a.createdAt DESC")
    List<Analysis> findByUserAndDateRange(String userId,
                                         java.time.LocalDateTime startDate,
                                         java.time.LocalDateTime endDate);
}