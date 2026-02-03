package com.polymarket.bot.exception;

import java.math.BigDecimal;

/**
 * Exception thrown when order slippage exceeds acceptable tolerance.
 */
public class SlippageExceededException extends TradingException {
    
    public SlippageExceededException(String message) {
        super(message);
    }
    
    public SlippageExceededException(BigDecimal expectedPrice, 
                                    BigDecimal actualPrice, 
                                    double tolerance) {
        super(String.format(
            "Slippage exceeded: expected %.4f, got %.4f (tolerance: %.2f%%)", 
            expectedPrice.doubleValue(), 
            actualPrice.doubleValue(), 
            tolerance * 100));
    }
}
