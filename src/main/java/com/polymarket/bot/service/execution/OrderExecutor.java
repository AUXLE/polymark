package com.polymarket.bot.service.execution;

import com.polymarket.bot.client.PolymarketApiClient;
import com.polymarket.bot.config.TradingConfigProperties;
import com.polymarket.bot.entity.Order;
import com.polymarket.bot.entity.Position;
import com.polymarket.bot.enums.OrderSide;
import com.polymarket.bot.enums.OrderStatus;
import com.polymarket.bot.enums.OrderType;
import com.polymarket.bot.exception.SlippageExceededException;
import com.polymarket.bot.metrics.TradingMetricsService;
import com.polymarket.bot.repository.OrderRepository;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Executes orders via Polymarket API with slippage checks.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class OrderExecutor {

    private final PolymarketApiClient apiClient;
    private final OrderRepository orderRepository;
    private final TradingConfigProperties config;
    private final TradingMetricsService metricsService;

    @Transactional
    public Optional<Order> executeMarketOrder(Position position, BigDecimal expectedPrice, BigDecimal size) {
        Timer.Sample sample = metricsService.startSignalDetectionTimer(); // reuse timer start
        try {
            double tolerance = config.getExecution().getSlippageTolerance();
            Optional<BigDecimal> marketPrice = apiClient.getMarketPrice(position.getMarketId());
            if (marketPrice.isEmpty()) {
                log.warn("No market price for {}", position.getMarketId());
                metricsService.recordOrderExecuted(OrderType.MARKET.name(), OrderStatus.FAILED.name());
                return Optional.empty();
            }
            BigDecimal actual = marketPrice.get();
            double diff = Math.abs(actual.subtract(expectedPrice).doubleValue() / expectedPrice.doubleValue());
            if (diff > tolerance) {
                throw new SlippageExceededException(expectedPrice, actual, tolerance);
            }

            // Opening a position = buying the outcome token (YES or NO); closing would use OrderSide.SELL elsewhere
            OrderSide side = OrderSide.BUY;
            Optional<String> extId = apiClient.placeOrder(position.getMarketId(), side.name(), actual, size);
            if (extId.isEmpty()) {
                metricsService.recordOrderExecuted(OrderType.MARKET.name(), OrderStatus.FAILED.name());
                return Optional.empty();
            }

            Order order = Order.builder()
                .positionId(position.getId())
                .marketId(position.getMarketId())
                .side(side)
                .orderType(OrderType.MARKET)
                .price(actual)
                .size(size)
                .externalOrderId(extId.get())
                .status(OrderStatus.SUBMITTED)
                .build();
            order = orderRepository.save(order);
            order.setStatus(OrderStatus.FILLED);
            orderRepository.save(order);
            metricsService.recordOrderExecuted(OrderType.MARKET.name(), OrderStatus.FILLED.name());
            return Optional.of(order);
        } finally {
            metricsService.recordOrderExecutionTime(sample, OrderType.MARKET.name());
        }
    }

    public Optional<Order> getOrder(Long orderId) {
        return orderRepository.findById(orderId);
    }
}
