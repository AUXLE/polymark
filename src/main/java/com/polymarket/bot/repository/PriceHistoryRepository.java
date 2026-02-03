package com.polymarket.bot.repository;

import com.polymarket.bot.entity.PricePoint;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Repository for PricePoint entity operations.
 */
@Repository
public interface PriceHistoryRepository extends JpaRepository<PricePoint, Long> {
    
    /**
     * Find recent price points for a market, ordered by timestamp DESC
     */
    @Query("SELECT p FROM PricePoint p WHERE p.marketId = :marketId " +
           "ORDER BY p.timestamp DESC")
    List<PricePoint> findRecentByMarketIdOrderByTimestampDesc(
        @Param("marketId") String marketId,
        Pageable pageable
    );
    
    /**
     * Find price points for a market within time range
     */
    @Query("SELECT p FROM PricePoint p WHERE p.marketId = :marketId " +
           "AND p.timestamp BETWEEN :startTime AND :endTime " +
           "ORDER BY p.timestamp ASC")
    List<PricePoint> findByMarketIdAndTimestampBetween(
        @Param("marketId") String marketId,
        @Param("startTime") Instant startTime,
        @Param("endTime") Instant endTime
    );
    
    /**
     * Find most recent price point for a market
     */
    Optional<PricePoint> findFirstByMarketIdOrderByTimestampDesc(String marketId);
    
    /**
     * Find all price points for a market, ordered by timestamp
     */
    List<PricePoint> findByMarketIdOrderByTimestampAsc(String marketId);
    
    /**
     * Count price points for a market
     */
    long countByMarketId(String marketId);
    
    /**
     * Delete old price points before specified time
     */
    void deleteByTimestampBefore(Instant before);
    
    /**
     * Delete price points for a market before specified time
     */
    void deleteByMarketIdAndTimestampBefore(String marketId, Instant before);
    
    /**
     * Find markets with price history
     */
    @Query("SELECT DISTINCT p.marketId FROM PricePoint p")
    List<String> findDistinctMarketIds();
    
    /**
     * Get average price for a market within time range
     */
    @Query("SELECT AVG(p.price) FROM PricePoint p " +
           "WHERE p.marketId = :marketId " +
           "AND p.timestamp BETWEEN :startTime AND :endTime")
    Double calculateAveragePriceInTimeRange(
        @Param("marketId") String marketId,
        @Param("startTime") Instant startTime,
        @Param("endTime") Instant endTime
    );
    
    /**
     * Check if market has sufficient price history
     */
    @Query("SELECT CASE WHEN COUNT(p) >= :minCount THEN true ELSE false END " +
           "FROM PricePoint p WHERE p.marketId = :marketId")
    boolean hasSufficientHistory(
        @Param("marketId") String marketId,
        @Param("minCount") long minCount
    );
}
