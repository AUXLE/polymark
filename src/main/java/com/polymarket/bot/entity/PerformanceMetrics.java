package com.polymarket.bot.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * PerformanceMetrics entity for caching calculated performance statistics.
 * Maps to the 'performance_metrics' table in Supabase.
 */
@Entity
@Table(name = "performance_metrics", 
    uniqueConstraints = @UniqueConstraint(
        name = "uk_performance_user_period",
        columnNames = {"user_id", "period_start", "period_end"}
    ),
    indexes = {
        @Index(name = "idx_performance_user_id", columnList = "user_id"),
        @Index(name = "idx_performance_period", columnList = "period_start, period_end")
    }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class PerformanceMetrics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @NotNull
    @Column(name = "period_start", nullable = false)
    private Instant periodStart;

    @NotNull
    @Column(name = "period_end", nullable = false)
    private Instant periodEnd;

    @Column(name = "total_pnl", precision = 10, scale = 2)
    private BigDecimal totalPnl;

    @Column(name = "trades_count")
    private Integer tradesCount;

    @Column(name = "wins_count")
    private Integer winsCount;

    @Column(name = "losses_count")
    private Integer lossesCount;

    @Column(name = "win_rate", precision = 5, scale = 4)
    private BigDecimal winRate;

    @Column(name = "profit_factor", precision = 10, scale = 4)
    private BigDecimal profitFactor;

    @Column(name = "max_drawdown", precision = 10, scale = 4)
    private BigDecimal maxDrawdown;

    @NotNull
    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Calculate win rate percentage
     */
    @Transient
    public double getWinRatePercentage() {
        return winRate != null ? winRate.doubleValue() * 100 : 0.0;
    }

    /**
     * Check if performance is positive
     */
    @Transient
    public boolean isProfitable() {
        return totalPnl != null && totalPnl.compareTo(BigDecimal.ZERO) > 0;
    }
}
