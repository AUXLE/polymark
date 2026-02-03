package com.polymarket.bot.config;

import com.polymarket.bot.metrics.TradingMetricsService;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

/**
 * Registers custom trading gauges with Micrometer.
 */
@Configuration
@Slf4j
@RequiredArgsConstructor
public class TradingMetricsConfiguration {

    private final MeterRegistry meterRegistry;
    private final TradingMetricsService tradingMetricsService;

    @PostConstruct
    public void registerGauges() {
        try {
            log.info("Registering trading gauges");
            Gauge.builder("trading.positions.active", tradingMetricsService, TradingMetricsService::getActivePositionsGauge)
                .description("Current number of active positions")
                .register(meterRegistry);
            Gauge.builder("trading.capital.allocated", tradingMetricsService, TradingMetricsService::getAllocatedCapitalGauge)
                .description("Current capital allocated to positions")
                .register(meterRegistry);
            Gauge.builder("trading.pnl.unrealized", tradingMetricsService, TradingMetricsService::getUnrealizedPnlGauge)
                .description("Current unrealized P&L")
                .register(meterRegistry);
        } catch (Exception e) {
            log.warn("Could not register trading gauges (metrics will still work): {}", e.getMessage());
        }
    }
}
