package com.polymarket.bot.service.position;

import com.polymarket.bot.config.TradingConfigProperties;
import com.polymarket.bot.entity.Position;
import com.polymarket.bot.enums.PositionSide;
import com.polymarket.bot.enums.PositionStatus;
import com.polymarket.bot.exception.PositionLimitExceededException;
import com.polymarket.bot.metrics.TradingMetricsService;
import com.polymarket.bot.repository.PositionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Manages opening, closing, and updating positions.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PositionManager {

    private final PositionRepository positionRepository;
    private final TrailingStopManager trailingStopManager;
    private final TradingConfigProperties config;
    private final TradingMetricsService metricsService;

    @Transactional
    public Position openPosition(Long userId, String marketId, PositionSide side, BigDecimal entryPrice, BigDecimal size, String tokenId) {
        long activeCount = positionRepository.countByUserIdAndStatus(userId, PositionStatus.ACTIVE);
        if (activeCount >= config.getPosition().getMaxPositions()) {
            throw new PositionLimitExceededException((int) activeCount, config.getPosition().getMaxPositions());
        }
        if (size.compareTo(config.getPosition().getMaxPositionSize()) > 0) {
            throw new IllegalArgumentException("Position size exceeds max allowed");
        }

        BigDecimal initialStop = trailingStopManager.calculateInitialStop(entryPrice, side);
        Position position = Position.builder()
            .userId(userId)
            .marketId(marketId)
            .tokenId(tokenId)
            .side(side)
            .entryPrice(entryPrice)
            .size(size)
            .trailingStop(initialStop)
            .entryTime(Instant.now())
            .status(PositionStatus.PENDING)
            .highestPrice(entryPrice)
            .lowestPrice(entryPrice)
            .build();
        Position saved = positionRepository.save(position);
        metricsService.recordPositionOpened(side, marketId);
        metricsService.recordPositionSize(size.doubleValue());
        refreshTradingGauges();
        return saved;
    }

    @Transactional
    public Optional<Position> closePosition(Long positionId, BigDecimal exitPrice, String closeReason) {
        return positionRepository.findById(positionId)
            .filter(p -> p.getStatus() == PositionStatus.ACTIVE)
            .map(p -> {
                p.setStatus(PositionStatus.CLOSED);
                p.setExitPrice(exitPrice);
                p.setExitTime(Instant.now());
                p.setCloseReason(closeReason);
                BigDecimal pnl = p.getSide() == PositionSide.YES
                    ? exitPrice.subtract(p.getEntryPrice()).multiply(p.getSize())
                    : p.getEntryPrice().subtract(exitPrice).multiply(p.getSize());
                p.setRealizedPnl(pnl);
                p.setUnrealizedPnl(null);
                Position saved = positionRepository.save(p);
                metricsService.recordPositionClosed(closeReason, p.getMarketId(), pnl.doubleValue());
                refreshTradingGauges();
                return saved;
            });
    }

    @Transactional
    public Optional<Position> updatePositionWithPrice(Long positionId, BigDecimal currentPrice) {
        return positionRepository.findById(positionId)
            .filter(p -> p.getStatus() == PositionStatus.ACTIVE)
            .map(p -> {
                p.setUnrealizedPnl(trailingStopManager.calculateUnrealizedPnl(p, currentPrice));
                BigDecimal newStop = trailingStopManager.calculateTrailingStop(p, currentPrice);
                p.setTrailingStop(newStop);
                if (p.getHighestPrice() == null || currentPrice.compareTo(p.getHighestPrice()) > 0) p.setHighestPrice(currentPrice);
                if (p.getLowestPrice() == null || currentPrice.compareTo(p.getLowestPrice()) < 0) p.setLowestPrice(currentPrice);
                return positionRepository.save(p);
            });
    }

    public List<Position> getActivePositions(Long userId) {
        return positionRepository.findByUserIdAndStatus(userId, PositionStatus.ACTIVE);
    }

    public Optional<Position> getPosition(Long positionId) {
        return positionRepository.findById(positionId);
    }

    public void setPositionActive(Position position) {
        position.setStatus(PositionStatus.ACTIVE);
        positionRepository.save(position);
        refreshTradingGauges();
    }

    private void refreshTradingGauges() {
        try {
            int activeCount = (int) positionRepository.countByStatus(PositionStatus.ACTIVE);
            BigDecimal sum = positionRepository.sumSizeByStatus(PositionStatus.ACTIVE);
            double allocated = sum != null ? sum.doubleValue() : 0.0;
            metricsService.updateActivePositions(activeCount);
            metricsService.updateAllocatedCapital(allocated);
        } catch (Exception e) {
            log.debug("Could not refresh trading gauges: {}", e.getMessage());
        }
    }
}
