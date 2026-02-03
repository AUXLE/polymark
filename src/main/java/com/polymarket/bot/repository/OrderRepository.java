package com.polymarket.bot.repository;

import com.polymarket.bot.entity.Order;
import com.polymarket.bot.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Order entity operations.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    /**
     * Find orders by position ID
     */
    List<Order> findByPositionId(Long positionId);
    
    /**
     * Find orders by position ID and status
     */
    List<Order> findByPositionIdAndStatus(Long positionId, OrderStatus status);
    
    /**
     * Find order by external order ID
     */
    Optional<Order> findByExternalOrderId(String externalOrderId);
    
    /**
     * Find orders by market ID
     */
    List<Order> findByMarketId(String marketId);
    
    /**
     * Find orders by status
     */
    List<Order> findByStatus(OrderStatus status);
    
    /**
     * Find pending orders older than specified time
     */
    @Query("SELECT o FROM Order o WHERE o.status = :status " +
           "AND o.createdAt < :before")
    List<Order> findPendingOrdersOlderThan(
        @Param("status") OrderStatus status,
        @Param("before") Instant before
    );
    
    /**
     * Count orders by position ID
     */
    long countByPositionId(Long positionId);
    
    /**
     * Check if position has filled orders
     */
    @Query("SELECT CASE WHEN COUNT(o) > 0 THEN true ELSE false END " +
           "FROM Order o WHERE o.positionId = :positionId AND o.status = :status")
    boolean hasFilledOrders(
        @Param("positionId") Long positionId,
        @Param("status") OrderStatus status
    );
    
    /**
     * Find most recent order for a position
     */
    Optional<Order> findFirstByPositionIdOrderByCreatedAtDesc(Long positionId);
    
    /**
     * Find orders within time range
     */
    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :startTime AND :endTime")
    List<Order> findByCreatedAtBetween(
        @Param("startTime") Instant startTime,
        @Param("endTime") Instant endTime
    );
    
    /**
     * Count orders by status within time range
     */
    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = :status " +
           "AND o.createdAt BETWEEN :startTime AND :endTime")
    long countByStatusAndTimeRange(
        @Param("status") OrderStatus status,
        @Param("startTime") Instant startTime,
        @Param("endTime") Instant endTime
    );
}
