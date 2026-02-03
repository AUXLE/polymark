package com.polymarket.bot.exception;

/**
 * Exception thrown when an order execution times out.
 */
public class OrderTimeoutException extends TradingException {
    
    public OrderTimeoutException(String message) {
        super(message);
    }
    
    public OrderTimeoutException(Long orderId, int timeoutSeconds) {
        super(String.format("Order %d timed out after %d seconds", 
            orderId, timeoutSeconds));
    }
}
