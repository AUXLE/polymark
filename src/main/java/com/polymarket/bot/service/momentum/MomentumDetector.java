package com.polymarket.bot.service.momentum;

import com.polymarket.bot.config.TradingConfigProperties;
import com.polymarket.bot.dto.MomentumSignal;
import com.polymarket.bot.entity.PricePoint;
import com.polymarket.bot.metrics.TradingMetricsService;
import com.polymarket.bot.enums.Direction;
import com.polymarket.bot.repository.PriceHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.math3.stat.descriptive.DescriptiveStatistics;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Detects momentum signals using M = price(t) - price(t-k) across multiple timeframes.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class MomentumDetector {

    private final TradingConfigProperties config;
    private final PriceHistoryRepository priceHistoryRepository;
    private final TradingMetricsService metricsService;

    /**
     * Calculate momentum across multiple timeframes. M = price(t) - price(t-k)
     */
    public Optional<MomentumSignal> detectMomentum(String marketId) {
        int maxLookback = config.getMomentum().getMaxLookback();
        List<PricePoint> history = priceHistoryRepository.findRecentByMarketIdOrderByTimestampDesc(
            marketId, PageRequest.of(0, maxLookback));

        if (history.size() < config.getMomentum().getMinHistorySize()) {
            log.debug("Insufficient price history for market {}: {} points", marketId, history.size());
            return Optional.empty();
        }

        List<Double> momentums = config.getMomentum().getLookbackPeriods().stream()
            .filter(k -> history.size() > k)
            .map(k -> calculateMomentum(history, k))
            .collect(Collectors.toList());

        if (momentums.isEmpty()) {
            return Optional.empty();
        }

        double avgMomentum = momentums.stream()
            .mapToDouble(Double::doubleValue)
            .average()
            .orElse(0.0);

        double persistence = calculatePersistence(history, config.getMomentum().getPersistenceWindow());
        double volatility = calculateVolatility(history, config.getMomentum().getVolatilityWindow());

        if (Math.abs(avgMomentum) < config.getMomentum().getMomentumThreshold()) {
            log.debug("Signal rejected: momentum {} below threshold {}", avgMomentum, config.getMomentum().getMomentumThreshold());
            return Optional.empty();
        }
        if (persistence < config.getMomentum().getMinPersistence()) {
            log.debug("Signal rejected: persistence {} below minimum {}", persistence, config.getMomentum().getMinPersistence());
            return Optional.empty();
        }
        if (volatility > config.getMomentum().getMaxVolatility()) {
            log.debug("Signal rejected: volatility {} above maximum {}", volatility, config.getMomentum().getMaxVolatility());
            return Optional.empty();
        }

        double currentPrice = history.get(0).getPriceAsDouble();

        MomentumSignal signal = MomentumSignal.builder()
            .marketId(marketId)
            .momentum(avgMomentum)
            .direction(avgMomentum > 0 ? Direction.UP : Direction.DOWN)
            .strength(normalizeStrength(avgMomentum))
            .persistence(persistence)
            .volatility(volatility)
            .price(BigDecimal.valueOf(currentPrice))
            .timestamp(Instant.now())
            .build();
        metricsService.recordSignalDetected(signal);
        metricsService.recordMomentum(signal.getMomentum());
        return Optional.of(signal);
    }

    private double calculateMomentum(List<PricePoint> history, int lookback) {
        double current = history.get(0).getPriceAsDouble();
        double past = history.get(lookback).getPriceAsDouble();
        return current - past;
    }

    private double calculatePersistence(List<PricePoint> history, int window) {
        if (history.size() < window + 1 || window <= 0) return 0.0;
        List<Double> changes = new ArrayList<>();
        for (int i = 0; i < window; i++) {
            changes.add(history.get(i).getPriceAsDouble() - history.get(i + 1).getPriceAsDouble());
        }
        if (changes.isEmpty()) return 0.0;
        long positiveCount = changes.stream().filter(c -> c > 0).count();
        long negativeCount = changes.stream().filter(c -> c < 0).count();
        return Math.max(positiveCount, negativeCount) / (double) changes.size();
    }

    private double calculateVolatility(List<PricePoint> history, int window) {
        if (history.size() < window + 1 || window <= 0) return 0.0;
        List<Double> returns = new ArrayList<>();
        for (int i = 0; i < window; i++) {
            double prev = history.get(i + 1).getPriceAsDouble();
            double curr = history.get(i).getPriceAsDouble();
            if (prev > 0) returns.add((curr - prev) / prev);
        }
        if (returns.isEmpty()) return 0.0;
        DescriptiveStatistics stats = new DescriptiveStatistics();
        returns.forEach(stats::addValue);
        double sd = stats.getStandardDeviation();
        return Double.isNaN(sd) ? 0.0 : sd;
    }

    private double normalizeStrength(double momentum) {
        return Math.min(Math.abs(momentum) / 0.10, 1.0);
    }
}
