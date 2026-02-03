package com.polymarket.bot.exception;

/**
 * Exception thrown when position limits are exceeded.
 */
public class PositionLimitExceededException extends TradingException {
    
    public PositionLimitExceededException(String message) {
        super(message);
    }
    
    public PositionLimitExceededException(int currentCount, int maxPositions) {
        super(String.format(
            "Position limit exceeded: %d active positions (max: %d)", 
            currentCount, maxPositions));
    }
}
