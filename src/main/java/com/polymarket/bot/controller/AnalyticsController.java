package com.polymarket.bot.controller;

import com.polymarket.bot.entity.PerformanceMetrics;
import com.polymarket.bot.repository.PerformanceMetricsRepository;
import com.polymarket.bot.repository.PositionRepository;
import com.polymarket.bot.enums.PositionStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Performance and trade analytics")
public class AnalyticsController {

    private final PositionRepository positionRepository;
    private final PerformanceMetricsRepository performanceMetricsRepository;

    @GetMapping("/performance")
    @Operation(summary = "Get performance summary for user")
    public ResponseEntity<Map<String, Object>> getPerformance(@RequestParam(defaultValue = "1") Long userId) {
        BigDecimal realizedPnl = positionRepository.calculateTotalRealizedPnl(userId, PositionStatus.CLOSED);
        BigDecimal unrealizedPnl = positionRepository.calculateTotalUnrealizedPnl(userId, PositionStatus.ACTIVE);
        if (realizedPnl == null) realizedPnl = BigDecimal.ZERO;
        if (unrealizedPnl == null) unrealizedPnl = BigDecimal.ZERO;

        Map<String, Object> summary = new HashMap<>();
        summary.put("userId", userId);
        summary.put("realizedPnl", realizedPnl);
        summary.put("unrealizedPnl", unrealizedPnl);
        summary.put("totalPnl", realizedPnl.add(unrealizedPnl));
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/performance/history")
    @Operation(summary = "Get aggregated performance metrics history for user")
    public List<PerformanceMetrics> getPerformanceHistory(@RequestParam(defaultValue = "1") Long userId) {
        return performanceMetricsRepository.findByUserIdOrderByPeriodStartDesc(userId);
    }
}
