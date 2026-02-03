package com.polymarket.bot.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * PricePoint entity representing a historical price data point.
 * Maps to the 'price_history' table in Supabase.
 */
@Entity
@Table(name = "price_history", indexes = {
    @Index(name = "idx_price_history_market_time", columnList = "market_id, timestamp DESC")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class PricePoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "market_id", nullable = false, length = 100)
    private String marketId;

    @NotNull
    @Positive
    @Column(nullable = false, precision = 10, scale = 8)
    private BigDecimal price;

    @NotNull
    @Column(nullable = false)
    private Instant timestamp;

    @NotNull
    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Get price as double for calculations
     */
    @Transient
    public double getPriceAsDouble() {
        return price.doubleValue();
    }
}
