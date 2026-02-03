package com.polymarket.bot.health;

import com.polymarket.bot.client.PolymarketApiClient;
import com.polymarket.bot.enums.PositionStatus;
import com.polymarket.bot.repository.PositionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Custom health indicator for trading system: DB, Polymarket API, active positions summary.
 */
@Component("tradingSystem")
@Slf4j
@RequiredArgsConstructor
public class TradingSystemHealthIndicator implements HealthIndicator {

    private final PositionRepository positionRepository;
    private final PolymarketApiClient polymarketApiClient;

    @Override
    public Health health() {
        try {
            long activeCount = positionRepository.countByStatus(PositionStatus.ACTIVE);
            BigDecimal allocated = positionRepository.sumSizeByStatus(PositionStatus.ACTIVE);
            if (allocated == null) allocated = BigDecimal.ZERO;

            boolean apiReachable = false;
            try {
                apiReachable = polymarketApiClient.getMarketPrice("health-check").isPresent();
            } catch (Exception e) {
                log.debug("Polymarket API check failed: {}", e.getMessage());
            }

            return Health.up()
                .withDetail("activePositions", activeCount)
                .withDetail("allocatedCapital", allocated.doubleValue())
                .withDetail("polymarketApiReachable", apiReachable)
                .build();
        } catch (Exception e) {
            log.warn("Trading system health check failed: {}", e.getMessage());
            return Health.down()
                .withDetail("error", e.getMessage())
                .build();
        }
    }
}
