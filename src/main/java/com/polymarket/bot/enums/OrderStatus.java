package com.polymarket.bot.enums;

/**
 * Enum representing the status of an order.
 */
public enum OrderStatus {
    /**
     * Order created but not yet submitted
     */
    PENDING,
    
    /**
     * Order submitted to exchange
     */
    SUBMITTED,
    
    /**
     * Order fully filled
     */
    FILLED,
    
    /**
     * Order cancelled
     */
    CANCELLED,
    
    /**
     * Order failed due to error
     */
    FAILED
}
