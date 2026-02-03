package com.polymarket.bot.dto;

import com.polymarket.bot.enums.Direction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * DTO representing a detected momentum signal.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MomentumSignal {
    
    private String marketId;
    
    private double momentum;
    
    private Direction direction;
    
    private double strength;
    
    private double persistence;
    
    private double volatility;
    
    private BigDecimal price;
    
    private Instant timestamp;
    
    /**
     * Check if signal is strong enough to trade
     */
    public boolean isTradeWorthy(double minStrength) {
        return strength >= minStrength;
    }
    
    /**
     * Check if signal is in upward direction
     */
    public boolean isUpward() {
        return direction == Direction.UP;
    }
    
    /**
     * Check if signal is in downward direction
     */
    public boolean isDownward() {
        return direction == Direction.DOWN;
    }
}
