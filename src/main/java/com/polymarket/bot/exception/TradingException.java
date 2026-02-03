package com.polymarket.bot.exception;

/**
 * Base exception for trading-related errors.
 */
public class TradingException extends RuntimeException {
    
    public TradingException(String message) {
        super(message);
    }
    
    public TradingException(String message, Throwable cause) {
        super(message, cause);
    }
}
