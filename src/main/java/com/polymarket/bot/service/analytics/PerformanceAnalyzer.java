package com.polymarket.bot.service.analytics;

import com.polymarket.bot.entity.PerformanceMetrics;
import com.polymarket.bot.entity.Position;
import com.polymarket.bot.enums.PositionStatus;
import com.polymarket.bot.repository.PositionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Calculates performance analytics (win rate, profit factor, max drawdown, etc.) from closed positions.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PerformanceAnalyzer {

    private final PositionRepository positionRepository;

    /**
     * Calculate performance metrics for a user over a time period.
     */
    public PerformanceMetrics calculateMetrics(Long userId, Instant periodStart, Instant periodEnd) {
        List<Position> closed = positionRepository.findClosedPositionsByUserAndTimeRange(
            userId, PositionStatus.CLOSED, periodStart, periodEnd);

        int tradesCount = closed.size();
        if (tradesCount == 0) {
            return PerformanceMetrics.builder()
                .userId(userId)
                .periodStart(periodStart)
                .periodEnd(periodEnd)
                .totalPnl(BigDecimal.ZERO)
                .tradesCount(0)
                .winsCount(0)
                .lossesCount(0)
                .winRate(BigDecimal.ZERO)
                .profitFactor(BigDecimal.ZERO)
                .maxDrawdown(BigDecimal.ZERO)
                .build();
        }

        BigDecimal totalPnl = closed.stream()
            .map(p -> p.getRealizedPnl() != null ? p.getRealizedPnl() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        int winsCount = (int) closed.stream()
            .filter(p -> p.getRealizedPnl() != null && p.getRealizedPnl().compareTo(BigDecimal.ZERO) > 0)
            .count();
        int lossesCount = (int) closed.stream()
            .filter(p -> p.getRealizedPnl() != null && p.getRealizedPnl().compareTo(BigDecimal.ZERO) < 0)
            .count();

        BigDecimal winRate = BigDecimal.valueOf(winsCount).divide(BigDecimal.valueOf(tradesCount), 4, RoundingMode.HALF_UP);

        BigDecimal grossProfit = closed.stream()
            .map(p -> p.getRealizedPnl() != null && p.getRealizedPnl().compareTo(BigDecimal.ZERO) > 0 ? p.getRealizedPnl() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal grossLoss = closed.stream()
            .map(p -> p.getRealizedPnl() != null && p.getRealizedPnl().compareTo(BigDecimal.ZERO) < 0 ? p.getRealizedPnl().abs() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal profitFactor = grossLoss.compareTo(BigDecimal.ZERO) == 0
            ? (grossProfit.compareTo(BigDecimal.ZERO) > 0 ? BigDecimal.valueOf(999.9999) : BigDecimal.ZERO)
            : grossProfit.divide(grossLoss, 4, RoundingMode.HALF_UP);

        double maxDrawdown = calculateMaxDrawdown(closed);
        BigDecimal maxDrawdownBd = BigDecimal.valueOf(maxDrawdown).setScale(4, RoundingMode.HALF_UP);

        return PerformanceMetrics.builder()
            .userId(userId)
            .periodStart(periodStart)
            .periodEnd(periodEnd)
            .totalPnl(totalPnl)
            .tradesCount(tradesCount)
            .winsCount(winsCount)
            .lossesCount(lossesCount)
            .winRate(winRate)
            .profitFactor(profitFactor)
            .maxDrawdown(maxDrawdownBd)
            .build();
    }

    /**
     * Calculate daily metrics for a user (for the given day in UTC).
     */
    @Cacheable(value = "performance", key = "#userId + '-' + #day.toEpochMilli()", unless = "#result.tradesCount == 0")
    public PerformanceMetrics calculateDailyMetrics(Long userId, Instant day) {
        Instant start = day.truncatedTo(ChronoUnit.DAYS);
        Instant end = start.plus(1, ChronoUnit.DAYS);
        return calculateMetrics(userId, start, end);
    }

    private double calculateMaxDrawdown(List<Position> closed) {
        double peak = 0.0;
        double maxDrawdown = 0.0;
        double running = 0.0;
        for (Position p : closed) {
            double pnl = p.getRealizedPnl() != null ? p.getRealizedPnl().doubleValue() : 0.0;
            running += pnl;
            if (running > peak) peak = running;
            double dd = peak - running;
            if (dd > maxDrawdown) maxDrawdown = dd;
        }
        return maxDrawdown;
    }
}
