package com.polymarket.bot.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.polymarket.bot.enums.Direction;
import com.polymarket.bot.enums.PositionSide;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for trade signal requests/responses.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TradeSignalDto {
    
    @NotBlank
    private String marketId;
    
    @NotNull
    private Direction direction;
    
    @NotNull
    private PositionSide recommendedSide;
    
    @NotNull
    @Positive
    private Double momentum;
    
    @NotNull
    @Positive
    private Double strength;
    
    @NotNull
    @Positive
    private Double persistence;
    
    @NotNull
    @Positive
    private Double volatility;
    
    @NotNull
    private BigDecimal currentPrice;
    
    @NotNull
    private BigDecimal recommendedSize;
    
    @NotNull
    private BigDecimal recommendedStopLoss;
    
    private String reason;
    
    private Boolean isTradeWorthy;
}
