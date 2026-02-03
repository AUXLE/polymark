package com.polymarket.bot.config;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.List;

/**
 * Configuration properties for trading parameters.
 */
@Configuration
@ConfigurationProperties(prefix = "trading")
@Data
@Validated
public class TradingConfigProperties {
    
    @NotNull
    private Boolean enabled = true;
    
    private Momentum momentum = new Momentum();
    private Position position = new Position();
    private Execution execution = new Execution();
    private Scheduler scheduler = new Scheduler();
    
    @Data
    public static class Momentum {
        
        @NotNull
        private List<Integer> lookbackPeriods = List.of(5, 10, 20);
        
        @Positive
        private double momentumThreshold = 0.02;
        
        @Positive
        private int persistenceWindow = 3;
        
        @Positive
        private int volatilityWindow = 20;
        
        @Positive
        private double minPersistence = 0.6;
        
        @Positive
        private double minStrength = 0.3;
        
        @Positive
        private double maxVolatility = 0.15;
        
        @Positive
        private int maxLookback = 30;
        
        @Positive
        private int minHistorySize = 25;
    }
    
    @Data
    public static class Position {
        
        @NotNull
        @Positive
        private BigDecimal maxPositionSize = BigDecimal.valueOf(100.0);
        
        @Positive
        private int maxPositions = 5;
        
        @Positive
        private double initialStopPct = 0.03;
        
        @Positive
        private double trailingPct = 0.02;
        
        @Positive
        private double minProfitToTrail = 0.01;
    }
    
    @Data
    public static class Execution {
        
        @Positive
        private double slippageTolerance = 0.005;
        
        @Positive
        private int orderTimeoutSeconds = 30;
        
        @Positive
        private int maxRetries = 3;
        
        @Positive
        private long retryDelayMs = 1000;
    }
    
    @Data
    public static class Scheduler {
        
        @Positive
        private long marketScanRate = 30000;  // 30 seconds
        
        @Positive
        private long positionMonitorRate = 10000;  // 10 seconds
        
        @Positive
        private long metricsCollectionRate = 60000;  // 1 minute
        
        @Positive
        private long priceUpdateRate = 5000;  // 5 seconds
    }
}
