package com.polymarket.bot.repository;

import com.polymarket.bot.entity.PerformanceMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Repository for PerformanceMetrics entity operations.
 */
@Repository
public interface PerformanceMetricsRepository extends JpaRepository<PerformanceMetrics, Long> {
    
    /**
     * Find performance metrics for a user and time period
     */
    Optional<PerformanceMetrics> findByUserIdAndPeriodStartAndPeriodEnd(
        Long userId,
        Instant periodStart,
        Instant periodEnd
    );
    
    /**
     * Find all performance metrics for a user
     */
    List<PerformanceMetrics> findByUserIdOrderByPeriodStartDesc(Long userId);
    
    /**
     * Find performance metrics within time range
     */
    @Query("SELECT pm FROM PerformanceMetrics pm " +
           "WHERE pm.userId = :userId " +
           "AND pm.periodStart >= :startTime " +
           "AND pm.periodEnd <= :endTime " +
           "ORDER BY pm.periodStart ASC")
    List<PerformanceMetrics> findByUserIdAndTimeRange(
        @Param("userId") Long userId,
        @Param("startTime") Instant startTime,
        @Param("endTime") Instant endTime
    );
    
    /**
     * Find most recent performance metrics for a user
     */
    Optional<PerformanceMetrics> findFirstByUserIdOrderByPeriodEndDesc(Long userId);
    
    /**
     * Delete old performance metrics before specified time
     */
    void deleteByPeriodEndBefore(Instant before);
    
    /**
     * Count performance records for a user
     */
    long countByUserId(Long userId);
    
    /**
     * Find users with performance metrics
     */
    @Query("SELECT DISTINCT pm.userId FROM PerformanceMetrics pm")
    List<Long> findDistinctUserIds();
}
