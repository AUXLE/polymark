package com.polymarket.bot.metrics;

import com.polymarket.bot.dto.MomentumSignal;
import com.polymarket.bot.enums.PositionSide;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Records custom trading metrics for Actuator/Prometheus.
 * Gauges are backed by atomic refs so they update when scraped.
 */
@Service
@RequiredArgsConstructor
public class TradingMetricsService {

    private final MeterRegistry meterRegistry;

    private final AtomicInteger activePositionsGauge = new AtomicInteger(0);
    private final AtomicReference<Double> allocatedCapitalGauge = new AtomicReference<>(0.0);
    private final AtomicReference<Double> unrealizedPnlGauge = new AtomicReference<>(0.0);

    public void recordSignalDetected(MomentumSignal signal) {
        Counter.builder("trading.signals.detected")
            .tag("direction", signal.getDirection().name())
            .tag("market", signal.getMarketId())
            .register(meterRegistry)
            .increment();
    }

    public void recordPositionOpened(PositionSide side, String marketId) {
        Counter.builder("trading.positions.opened")
            .tag("side", side.name())
            .tag("market", marketId)
            .register(meterRegistry)
            .increment();
    }

    public void recordPositionClosed(String reason, String marketId, double pnl) {
        Counter.builder("trading.positions.closed")
            .tag("reason", reason)
            .tag("market", marketId)
            .register(meterRegistry)
            .increment();
        recordTradePnl(pnl);
    }

    public void recordOrderExecuted(String orderType, String status) {
        Counter.builder("trading.orders.executed")
            .tag("type", orderType)
            .tag("status", status)
            .register(meterRegistry)
            .increment();
    }

    public void recordError(String errorType) {
        Counter.builder("trading.errors.count")
            .tag("error_type", errorType)
            .register(meterRegistry)
            .increment();
    }

    public void updateActivePositions(int count) {
        activePositionsGauge.set(count);
    }

    public void updateAllocatedCapital(double amount) {
        allocatedCapitalGauge.set(amount);
    }

    public void updateUnrealizedPnl(double pnl) {
        unrealizedPnlGauge.set(pnl);
    }

    public int getActivePositionsGauge() {
        return activePositionsGauge.get();
    }

    public double getAllocatedCapitalGauge() {
        return allocatedCapitalGauge.get();
    }

    public double getUnrealizedPnlGauge() {
        return unrealizedPnlGauge.get();
    }

    public void recordTradePnl(double pnl) {
        meterRegistry.summary("trading.trade.pnl", "result", pnl > 0 ? "profit" : "loss")
            .record(pnl);
    }

    public void recordPositionSize(double size) {
        meterRegistry.summary("trading.position.size").record(size);
    }

    public void recordMomentum(double momentum) {
        meterRegistry.summary("trading.price.momentum").record(Math.abs(momentum));
    }

    public Timer.Sample startSignalDetectionTimer() {
        return Timer.start(meterRegistry);
    }

    public void recordSignalDetectionTime(Timer.Sample sample) {
        sample.stop(Timer.builder("trading.signal.detection.time").register(meterRegistry));
    }

    public void recordOrderExecutionTime(Timer.Sample sample, String orderType) {
        sample.stop(Timer.builder("trading.order.execution.time")
            .tag("type", orderType)
            .register(meterRegistry));
    }

    public void recordApiCallDuration(Timer.Sample sample, String endpoint, boolean success) {
        sample.stop(Timer.builder("trading.api.call.duration")
            .tag("endpoint", endpoint)
            .tag("success", String.valueOf(success))
            .register(meterRegistry));
    }
}
