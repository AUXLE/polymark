package com.polymarket.bot.repository;

import com.polymarket.bot.entity.Position;
import com.polymarket.bot.enums.PositionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Position entity operations.
 */
@Repository
public interface PositionRepository extends JpaRepository<Position, Long> {
    
    /**
     * Find all active positions for a user
     */
    List<Position> findByUserIdAndStatus(Long userId, PositionStatus status);
    
    /**
     * Find all active positions for a user with pessimistic lock
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Position p WHERE p.userId = :userId AND p.status = :status")
    List<Position> findByUserIdAndStatusWithLock(
        @Param("userId") Long userId, 
        @Param("status") PositionStatus status
    );
    
    /**
     * Find all active positions across all users
     */
    List<Position> findByStatus(PositionStatus status);
    
    /**
     * Find positions by market ID
     */
    List<Position> findByMarketId(String marketId);
    
    /**
     * Find active position for user in specific market
     */
    Optional<Position> findByUserIdAndMarketIdAndStatus(
        Long userId, 
        String marketId, 
        PositionStatus status
    );
    
    /**
     * Count active positions for a user
     */
    long countByUserIdAndStatus(Long userId, PositionStatus status);
    
    /**
     * Calculate total allocated capital for a user
     */
    @Query("SELECT COALESCE(SUM(p.size), 0) FROM Position p " +
           "WHERE p.userId = :userId AND p.status = :status")
    BigDecimal sumSizeByUserIdAndStatus(
        @Param("userId") Long userId, 
        @Param("status") PositionStatus status
    );
    
    /**
     * Find positions within a time range
     */
    @Query("SELECT p FROM Position p WHERE p.entryTime BETWEEN :startTime AND :endTime")
    List<Position> findByEntryTimeBetween(
        @Param("startTime") Instant startTime, 
        @Param("endTime") Instant endTime
    );
    
    /**
     * Find closed positions for a user
     */
    Page<Position> findByUserIdAndStatusOrderByExitTimeDesc(
        Long userId, 
        PositionStatus status, 
        Pageable pageable
    );
    
    /**
     * Distinct user IDs that have at least one closed position in the time range (for metrics aggregation).
     */
    @Query("SELECT DISTINCT p.userId FROM Position p WHERE p.status = :status " +
           "AND p.exitTime BETWEEN :startTime AND :endTime")
    List<Long> findDistinctUserIdsWithClosedPositionsInRange(
        @Param("status") PositionStatus status,
        @Param("startTime") Instant startTime,
        @Param("endTime") Instant endTime
    );

    /**
     * Find positions closed within time range for performance calculation
     */
    @Query("SELECT p FROM Position p WHERE p.userId = :userId " +
           "AND p.status = :status " +
           "AND p.exitTime BETWEEN :startTime AND :endTime " +
           "ORDER BY p.exitTime DESC")
    List<Position> findClosedPositionsByUserAndTimeRange(
        @Param("userId") Long userId,
        @Param("status") PositionStatus status,
        @Param("startTime") Instant startTime,
        @Param("endTime") Instant endTime
    );
    
    /**
     * Calculate total P&L for a user
     */
    @Query("SELECT COALESCE(SUM(p.realizedPnl), 0) FROM Position p " +
           "WHERE p.userId = :userId AND p.status = :status")
    BigDecimal calculateTotalRealizedPnl(
        @Param("userId") Long userId,
        @Param("status") PositionStatus status
    );
    
    /**
     * Calculate total unrealized P&L for active positions
     */
    @Query("SELECT COALESCE(SUM(p.unrealizedPnl), 0) FROM Position p " +
           "WHERE p.userId = :userId AND p.status = :status")
    BigDecimal calculateTotalUnrealizedPnl(
        @Param("userId") Long userId,
        @Param("status") PositionStatus status
    );
    
    /**
     * Find positions that need stop loss check (active with trailing stop)
     */
    @Query("SELECT p FROM Position p WHERE p.status = :status " +
           "AND p.trailingStop IS NOT NULL")
    List<Position> findPositionsNeedingStopCheck(@Param("status") PositionStatus status);

    /**
     * Count positions by status (all users)
     */
    long countByStatus(PositionStatus status);

    /**
     * Sum size of positions by status (all users)
     */
    @Query("SELECT COALESCE(SUM(p.size), 0) FROM Position p WHERE p.status = :status")
    BigDecimal sumSizeByStatus(@Param("status") PositionStatus status);
}
