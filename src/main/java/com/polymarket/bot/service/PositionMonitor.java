package com.polymarket.bot.service;

import com.polymarket.bot.client.PolymarketApiClient;
import com.polymarket.bot.config.TradingConfigProperties;
import com.polymarket.bot.entity.Position;
import com.polymarket.bot.enums.PositionStatus;
import com.polymarket.bot.repository.PositionRepository;
import com.polymarket.bot.service.position.PositionManager;
import com.polymarket.bot.service.position.TrailingStopManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Monitors active positions and triggers trailing stop checks.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class PositionMonitor {

    private final PositionRepository positionRepository;
    private final PositionManager positionManager;
    private final TrailingStopManager trailingStopManager;
    private final PolymarketApiClient apiClient;
    private final TradingConfigProperties config;

    @Scheduled(fixedDelayString = "${trading.scheduler.position-monitor-rate:10000}")
    public void monitorPositions() {
        if (!config.getEnabled()) return;
        List<Position> active = positionRepository.findByStatus(PositionStatus.ACTIVE);
        for (Position pos : active) {
            apiClient.getMarketPrice(pos.getMarketId()).ifPresent(price -> {
                positionManager.updatePositionWithPrice(pos.getId(), price);
                positionRepository.findById(pos.getId()).filter(p -> p.getStatus() == PositionStatus.ACTIVE)
                    .ifPresent(p -> {
                        if (trailingStopManager.isStopHit(p, price)) {
                            log.info("Trailing stop hit for position {} at price {}", p.getId(), price);
                            positionManager.closePosition(p.getId(), price, "trailing_stop");
                        }
                    });
            });
        }
    }
}
