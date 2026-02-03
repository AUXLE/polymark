package com.polymarket.bot.service;

import com.polymarket.bot.config.TradingConfigProperties;
import com.polymarket.bot.repository.PriceHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Scheduled scanner that checks markets for momentum signals.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class MarketScanner {

    private final TradingOrchestrator tradingOrchestrator;
    private final PriceHistoryRepository priceHistoryRepository;
    private final TradingConfigProperties config;

    @Scheduled(fixedDelayString = "${trading.scheduler.market-scan-rate:30000}")
    public void scanMarkets() {
        if (!config.getEnabled()) return;
        List<String> marketIds = priceHistoryRepository.findDistinctMarketIds();
        if (marketIds.isEmpty()) {
            log.trace("No markets with price history to scan");
            return;
        }
        var signals = tradingOrchestrator.scanMarkets(marketIds);
        if (!signals.isEmpty()) {
            log.info("Detected {} momentum signal(s)", signals.size());
        }
    }
}
