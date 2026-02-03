package com.polymarket.bot.service.analytics;

import com.polymarket.bot.entity.PerformanceMetrics;
import com.polymarket.bot.enums.PositionStatus;
import com.polymarket.bot.repository.PerformanceMetricsRepository;
import com.polymarket.bot.repository.PositionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Scheduled job that aggregates performance metrics and stores them in performance_metrics table.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class MetricsAggregator {

    private final PerformanceAnalyzer performanceAnalyzer;
    private final PerformanceMetricsRepository performanceMetricsRepository;
    private final PositionRepository positionRepository;

    /**
     * Aggregate daily metrics for users who had closed positions in the period. Runs once per day.
     */
    @Scheduled(cron = "${trading.scheduler.metrics-aggregation-cron:0 0 1 * * ?}") // 01:00 UTC daily
    @Transactional
    public void aggregateDailyMetrics() {
        log.info("Aggregating daily performance metrics");
        Instant yesterdayStart = Instant.now().truncatedTo(ChronoUnit.DAYS).minus(1, ChronoUnit.DAYS);
        Instant yesterdayEnd = yesterdayStart.plus(1, ChronoUnit.DAYS);

        List<Long> userIds = positionRepository.findDistinctUserIdsWithClosedPositionsInRange(
            PositionStatus.CLOSED, yesterdayStart, yesterdayEnd);
        if (userIds.isEmpty()) {
            userIds = List.of(1L); // bootstrap: still compute for user 1 so first run can populate
        }

        for (Long userId : userIds) {
            try {
                PerformanceMetrics metrics = performanceAnalyzer.calculateMetrics(userId, yesterdayStart, yesterdayEnd);
                if (metrics.getTradesCount() != null && metrics.getTradesCount() > 0) {
                    if (performanceMetricsRepository.findByUserIdAndPeriodStartAndPeriodEnd(userId, yesterdayStart, yesterdayEnd).isEmpty()) {
                        performanceMetricsRepository.save(metrics);
                    }
                }
            } catch (Exception e) {
                log.warn("Failed to aggregate metrics for user {}: {}", userId, e.getMessage());
            }
        }
    }
}
