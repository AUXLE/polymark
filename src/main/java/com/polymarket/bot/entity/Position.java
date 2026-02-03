package com.polymarket.bot.entity;

import com.polymarket.bot.enums.PositionSide;
import com.polymarket.bot.enums.PositionStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Position entity representing an active or closed trading position.
 * Maps to the 'positions' table in Supabase.
 * 
 * Uses optimistic locking to prevent concurrent modification issues.
 */
@Entity
@Table(name = "positions", indexes = {
    @Index(name = "idx_positions_user_status", columnList = "user_id, status"),
    @Index(name = "idx_positions_market_status", columnList = "market_id, status"),
    @Index(name = "idx_positions_entry_time", columnList = "entry_time")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Position {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @NotBlank
    @Column(name = "market_id", nullable = false, length = 100)
    private String marketId;

    @Column(name = "token_id", length = 100)
    private String tokenId;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private PositionSide side;

    @NotNull
    @Positive
    @Column(name = "entry_price", nullable = false, precision = 10, scale = 8)
    private BigDecimal entryPrice;

    @Column(name = "exit_price", precision = 10, scale = 8)
    private BigDecimal exitPrice;

    @NotNull
    @Column(name = "entry_time", nullable = false)
    private Instant entryTime;

    @Column(name = "exit_time")
    private Instant exitTime;

    @NotNull
    @Positive
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal size;

    @NotNull
    @Column(name = "trailing_stop", nullable = false, precision = 10, scale = 8)
    private BigDecimal trailingStop;

    @Column(name = "highest_price", precision = 10, scale = 8)
    private BigDecimal highestPrice;

    @Column(name = "lowest_price", precision = 10, scale = 8)
    private BigDecimal lowestPrice;

    @Column(name = "unrealized_pnl", precision = 10, scale = 2)
    private BigDecimal unrealizedPnl;

    @Column(name = "realized_pnl", precision = 10, scale = 2)
    private BigDecimal realizedPnl;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private PositionStatus status = PositionStatus.PENDING;

    @Column(name = "close_reason", length = 50)
    private String closeReason;

    @NotNull
    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @NotNull
    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @Version
    @Column(nullable = false)
    @Builder.Default
    private Long version = 0L;

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * Check if position is active (open and tradeable)
     */
    @Transient
    public boolean isActive() {
        return status == PositionStatus.ACTIVE;
    }

    /**
     * Check if position is closed
     */
    @Transient
    public boolean isClosed() {
        return status == PositionStatus.CLOSED;
    }

    /**
     * Calculate position duration
     */
    @Transient
    public long getDurationSeconds() {
        Instant end = exitTime != null ? exitTime : Instant.now();
        return java.time.Duration.between(entryTime, end).getSeconds();
    }
}
