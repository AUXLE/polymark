package com.polymarket.bot.exception;

/**
 * Exception thrown when there is insufficient liquidity to execute an order.
 */
public class InsufficientLiquidityException extends TradingException {
    
    public InsufficientLiquidityException(String message) {
        super(message);
    }
    
    public InsufficientLiquidityException(String marketId, double requestedSize) {
        super(String.format("Insufficient liquidity in market %s for size %.2f", 
            marketId, requestedSize));
    }
}
