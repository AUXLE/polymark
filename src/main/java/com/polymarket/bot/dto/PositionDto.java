package com.polymarket.bot.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.polymarket.bot.enums.PositionSide;
import com.polymarket.bot.enums.PositionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * DTO for Position data transfer.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PositionDto {
    
    private Long id;
    
    private Long userId;
    
    private String marketId;
    
    private String tokenId;
    
    private PositionSide side;
    
    private BigDecimal entryPrice;
    
    private BigDecimal exitPrice;
    
    private Instant entryTime;
    
    private Instant exitTime;
    
    private BigDecimal size;
    
    private BigDecimal trailingStop;
    
    private BigDecimal highestPrice;
    
    private BigDecimal lowestPrice;
    
    private BigDecimal unrealizedPnl;
    
    private BigDecimal realizedPnl;
    
    private PositionStatus status;
    
    private String closeReason;
    
    private Instant createdAt;
    
    private Instant updatedAt;
    
    private Long version;
    
    // Calculated fields
    private Long durationSeconds;
    
    private BigDecimal returnPercentage;
}
