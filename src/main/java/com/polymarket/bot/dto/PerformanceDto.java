package com.polymarket.bot.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * DTO for Performance metrics data transfer.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PerformanceDto {
    
    private Long userId;
    
    private Instant periodStart;
    
    private Instant periodEnd;
    
    private BigDecimal totalPnl;
    
    private Integer tradesCount;
    
    private Integer winsCount;
    
    private Integer lossesCount;
    
    private Double winRatePercentage;
    
    private BigDecimal profitFactor;
    
    private BigDecimal maxDrawdown;
    
    private BigDecimal averageWin;
    
    private BigDecimal averageLoss;
    
    private BigDecimal sharpeRatio;
    
    private Long averageTradeDurationSeconds;
    
    private Boolean isProfitable;
}
