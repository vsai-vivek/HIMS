package com.hims.omega.frontoffice.repository;

import com.hims.omega.frontoffice.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    
    // Basic queries by staff and action
    List<AuditLog> findByStaffId(String staffId);
    
    Page<AuditLog> findByStaffId(String staffId, Pageable pageable);
    
    List<AuditLog> findByAction(String action);
    
    Page<AuditLog> findByAction(String action, Pageable pageable);
    
    List<AuditLog> findByActionIn(List<String> actions);
    
    // Entity-specific queries
    List<AuditLog> findByEntityType(String entityType);
    
    Page<AuditLog> findByEntityType(String entityType, Pageable pageable);
    
    List<AuditLog> findByEntityId(String entityId);
    
    List<AuditLog> findByEntityTypeAndEntityId(String entityType, String entityId);
    
    @Query("SELECT a FROM AuditLog a WHERE " +
           "a.entityType = :entityType AND a.entityId = :entityId " +
           "ORDER BY a.timestamp DESC")
    List<AuditLog> findEntityAuditTrail(
            @Param("entityType") String entityType, 
            @Param("entityId") String entityId);
    
    // Date range filtering
    List<AuditLog> findByTimestampBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT a FROM AuditLog a WHERE " +
           "a.timestamp BETWEEN :startDate AND :endDate " +
           "ORDER BY a.timestamp DESC")
    Page<AuditLog> findByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);
    
    // Combined filtering queries
    @Query("SELECT a FROM AuditLog a WHERE " +
           "(:staffId IS NULL OR a.staffId = :staffId) AND " +
           "(:action IS NULL OR a.action = :action) AND " +
           "(:entityType IS NULL OR a.entityType = :entityType) AND " +
           "(:entityId IS NULL OR a.entityId = :entityId) AND " +
           "a.timestamp BETWEEN :startDate AND :endDate " +
           "ORDER BY a.timestamp DESC")
    Page<AuditLog> findWithFilters(
            @Param("staffId") String staffId,
            @Param("action") String action,
            @Param("entityType") String entityType,
            @Param("entityId") String entityId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);
    
    // Staff action tracking
    @Query("SELECT a FROM AuditLog a WHERE " +
           "a.staffId = :staffId AND " +
           "a.timestamp BETWEEN :startDate AND :endDate " +
           "ORDER BY a.timestamp DESC")
    List<AuditLog> findStaffActionsByDateRange(
            @Param("staffId") String staffId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT a FROM AuditLog a WHERE " +
           "a.staffId = :staffId AND " +
           "a.action = :action AND " +
           "a.timestamp BETWEEN :startDate AND :endDate " +
           "ORDER BY a.timestamp DESC")
    List<AuditLog> findStaffSpecificActionsByDateRange(
            @Param("staffId") String staffId,
            @Param("action") String action,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    // Recent activity queries
    @Query("SELECT a FROM AuditLog a ORDER BY a.timestamp DESC")
    Page<AuditLog> findRecentActivity(Pageable pageable);
    
    @Query("SELECT a FROM AuditLog a WHERE " +
           "a.timestamp >= :since " +
           "ORDER BY a.timestamp DESC")
    List<AuditLog> findRecentActivitySince(@Param("since") LocalDateTime since);
    
    // Today's activity
    @Query("SELECT a FROM AuditLog a WHERE " +
           "DATE(a.timestamp) = :currentDate " +
           "ORDER BY a.timestamp DESC")
    List<AuditLog> findTodaysActivity(@Param("currentDate") LocalDateTime currentDate);
    
    @Query("SELECT a FROM AuditLog a WHERE " +
           "a.staffId = :staffId AND " +
           "DATE(a.timestamp) = :currentDate " +
           "ORDER BY a.timestamp DESC")
    List<AuditLog> findTodaysActivityByStaff(@Param("staffId") String staffId,@Param("currentDate") LocalDateTime currentDate);
    
    // Search by description or content
    @Query("SELECT a FROM AuditLog a WHERE " +
           "LOWER(a.description) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "ORDER BY a.timestamp DESC")
    List<AuditLog> findByDescriptionContaining(@Param("keyword") String keyword);
    
    @Query("SELECT a FROM AuditLog a WHERE " +
           "LOWER(a.oldValue) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.newValue) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "ORDER BY a.timestamp DESC")
    List<AuditLog> findByValueContaining(@Param("keyword") String keyword);
    
    // IP address and user agent tracking
    List<AuditLog> findByIpAddress(String ipAddress);
    
    @Query("SELECT a FROM AuditLog a WHERE " +
           "a.ipAddress = :ipAddress AND " +
           "a.timestamp BETWEEN :startDate AND :endDate " +
           "ORDER BY a.timestamp DESC")
    List<AuditLog> findByIpAddressAndDateRange(
            @Param("ipAddress") String ipAddress,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    // Login/logout tracking
    @Query("SELECT a FROM AuditLog a WHERE " +
           "a.action IN ('LOGIN', 'LOGOUT') AND " +
           "a.timestamp BETWEEN :startDate AND :endDate " +
           "ORDER BY a.timestamp DESC")
    List<AuditLog> findLoginLogoutActivity(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT a FROM AuditLog a WHERE " +
           "a.staffId = :staffId AND " +
           "a.action IN ('LOGIN', 'LOGOUT') AND " +
           "a.timestamp BETWEEN :startDate AND :endDate " +
           "ORDER BY a.timestamp DESC")
    List<AuditLog> findStaffLoginLogoutActivity(
            @Param("staffId") String staffId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    // Statistics queries
    @Query("SELECT COUNT(a) FROM AuditLog a WHERE " +
           "a.timestamp BETWEEN :startDate AND :endDate")
    Long countAuditLogsByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT a.action, COUNT(a) FROM AuditLog a WHERE " +
           "a.timestamp BETWEEN :startDate AND :endDate " +
           "GROUP BY a.action " +
           "ORDER BY COUNT(a) DESC")
    List<Object[]> countActionsByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT a.staffId, COUNT(a) FROM AuditLog a WHERE " +
           "a.timestamp BETWEEN :startDate AND :endDate " +
           "GROUP BY a.staffId " +
           "ORDER BY COUNT(a) DESC")
    List<Object[]> countActionsByStaffAndDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT a.entityType, COUNT(a) FROM AuditLog a WHERE " +
           "a.timestamp BETWEEN :startDate AND :endDate " +
           "GROUP BY a.entityType " +
           "ORDER BY COUNT(a) DESC")
    List<Object[]> countActionsByEntityTypeAndDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    // Daily activity summaries
    @Query("SELECT DATE(a.timestamp), COUNT(a) FROM AuditLog a WHERE " +
           "a.timestamp BETWEEN :startDate AND :endDate " +
           "GROUP BY DATE(a.timestamp) " +
           "ORDER BY DATE(a.timestamp)")
    List<Object[]> getDailyActivitySummary(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT DATE(a.timestamp), a.staffId, COUNT(a) FROM AuditLog a WHERE " +
           "a.timestamp BETWEEN :startDate AND :endDate " +
           "GROUP BY DATE(a.timestamp), a.staffId " +
           "ORDER BY DATE(a.timestamp), a.staffId")
    List<Object[]> getDailyActivityByStaff(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    // Most active staff members
    @Query("SELECT a.staffId, COUNT(a) as actionCount FROM AuditLog a WHERE " +
           "a.timestamp BETWEEN :startDate AND :endDate " +
           "GROUP BY a.staffId " +
           "ORDER BY COUNT(a) DESC")
    List<Object[]> findMostActiveStaff(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);
    
    // Suspicious activity detection
    @Query("SELECT a FROM AuditLog a WHERE " +
           "a.action = 'DELETE' AND " +
           "a.timestamp BETWEEN :startDate AND :endDate " +
           "ORDER BY a.timestamp DESC")
    List<AuditLog> findDeleteActions(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT a.staffId, COUNT(a) FROM AuditLog a WHERE " +
           "a.action = :action AND " +
           "a.timestamp BETWEEN :startDate AND :endDate " +
           "GROUP BY a.staffId " +
           "HAVING COUNT(a) > :threshold " +
           "ORDER BY COUNT(a) DESC")
    List<Object[]> findHighFrequencyActions(
            @Param("action") String action,
            @Param("threshold") Long threshold,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    // Audit trail export queries
    @Query("SELECT a FROM AuditLog a WHERE " +
           "a.timestamp BETWEEN :startDate AND :endDate " +
           "ORDER BY a.timestamp")
    List<AuditLog> findAuditTrailForExport(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT a FROM AuditLog a WHERE " +
           "a.entityType = :entityType AND " +
           "a.timestamp BETWEEN :startDate AND :endDate " +
           "ORDER BY a.timestamp")
    List<AuditLog> findEntityTypeAuditTrailForExport(
            @Param("entityType") String entityType,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}