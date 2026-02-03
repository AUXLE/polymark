package com.polymarket.bot.enums;

/**
 * Enum representing the status of a trading position.
 */
public enum PositionStatus {
    /**
     * Position is pending order execution
     */
    PENDING,
    
    /**
     * Position is active and being monitored
     */
    ACTIVE,
    
    /**
     * Position has been closed
     */
    CLOSED,
    
    /**
     * Position failed to open due to error
     */
    FAILED,
    
    /**
     * Position was rejected (e.g., risk limits exceeded)
     */
    REJECTED
}
