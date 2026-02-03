package com.polymarket.bot.exception;

import com.polymarket.bot.metrics.TradingMetricsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Global exception handler. Records errors to metrics and returns consistent API responses.
 */
@RestControllerAdvice
@Slf4j
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final TradingMetricsService metricsService;

    private void recordErrorSafely(String errorType) {
        try {
            metricsService.recordError(errorType);
        } catch (Exception e) {
            log.debug("Could not record error metric: {}", e.getMessage());
        }
    }

    @ExceptionHandler(TradingException.class)
    public ResponseEntity<Map<String, Object>> handleTrading(TradingException ex) {
        recordErrorSafely(ex.getClass().getSimpleName());
        log.warn("Trading error: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(Map.of("error", ex.getClass().getSimpleName(), "message", ex.getMessage()));
    }

    @ExceptionHandler(PositionLimitExceededException.class)
    public ResponseEntity<Map<String, Object>> handlePositionLimit(PositionLimitExceededException ex) {
        recordErrorSafely("PositionLimitExceeded");
        log.warn("Position limit: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(Map.of("error", "PositionLimitExceeded", "message", ex.getMessage()));
    }

    @ExceptionHandler(SlippageExceededException.class)
    public ResponseEntity<Map<String, Object>> handleSlippage(SlippageExceededException ex) {
        recordErrorSafely("SlippageExceeded");
        log.warn("Slippage: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(Map.of("error", "SlippageExceeded", "message", ex.getMessage()));
    }

    @ExceptionHandler(OrderTimeoutException.class)
    public ResponseEntity<Map<String, Object>> handleOrderTimeout(OrderTimeoutException ex) {
        recordErrorSafely("OrderTimeout");
        log.warn("Order timeout: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT)
            .body(Map.of("error", "OrderTimeout", "message", ex.getMessage()));
    }

    @ExceptionHandler(InsufficientLiquidityException.class)
    public ResponseEntity<Map<String, Object>> handleInsufficientLiquidity(InsufficientLiquidityException ex) {
        recordErrorSafely("InsufficientLiquidity");
        log.warn("Insufficient liquidity: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(Map.of("error", "InsufficientLiquidity", "message", ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        recordErrorSafely("IllegalArgument");
        log.warn("Bad request: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(Map.of("error", "IllegalArgument", "message", ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleOther(Exception ex) {
        recordErrorSafely("Unknown");
        log.error("Unhandled error", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Map.of("error", "InternalError", "message", ex.getMessage() != null ? ex.getMessage() : "Unknown error"));
    }
}
