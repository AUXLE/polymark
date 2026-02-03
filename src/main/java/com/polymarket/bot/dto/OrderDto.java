package com.polymarket.bot.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.polymarket.bot.enums.OrderSide;
import com.polymarket.bot.enums.OrderStatus;
import com.polymarket.bot.enums.OrderType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * DTO for Order data transfer.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderDto {
    
    private Long id;
    
    private Long positionId;
    
    private String marketId;
    
    private OrderSide side;
    
    private OrderType orderType;
    
    private BigDecimal price;
    
    private BigDecimal size;
    
    private String externalOrderId;
    
    private OrderStatus status;
    
    private Instant createdAt;
    
    private Instant updatedAt;
}
