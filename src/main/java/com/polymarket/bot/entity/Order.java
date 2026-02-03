package com.polymarket.bot.entity;

import com.polymarket.bot.enums.OrderSide;
import com.polymarket.bot.enums.OrderStatus;
import com.polymarket.bot.enums.OrderType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Order entity representing a buy or sell order on Polymarket.
 * Maps to the 'orders' table in Supabase.
 */
@Entity
@Table(name = "orders", indexes = {
    @Index(name = "idx_orders_position", columnList = "position_id"),
    @Index(name = "idx_orders_external", columnList = "external_order_id"),
    @Index(name = "idx_orders_status", columnList = "status"),
    @Index(name = "idx_orders_created_at", columnList = "created_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "position_id", nullable = false)
    private Long positionId;

    @NotBlank
    @Column(name = "market_id", nullable = false, length = 100)
    private String marketId;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private OrderSide side;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "order_type", nullable = false, length = 10)
    private OrderType orderType;

    @NotNull
    @Positive
    @Column(nullable = false, precision = 10, scale = 8)
    private BigDecimal price;

    @NotNull
    @Positive
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal size;

    @Column(name = "external_order_id", length = 100)
    private String externalOrderId;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING;

    @NotNull
    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @NotNull
    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * Check if order is pending
     */
    @Transient
    public boolean isPending() {
        return status == OrderStatus.PENDING;
    }

    /**
     * Check if order is filled
     */
    @Transient
    public boolean isFilled() {
        return status == OrderStatus.FILLED;
    }

    /**
     * Check if order is in final state
     */
    @Transient
    public boolean isFinal() {
        return status == OrderStatus.FILLED || 
               status == OrderStatus.CANCELLED || 
               status == OrderStatus.FAILED;
    }
}
