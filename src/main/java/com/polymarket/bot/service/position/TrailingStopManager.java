package com.polymarket.bot.service.position;

import com.polymarket.bot.config.TradingConfigProperties;
import com.polymarket.bot.entity.Position;
import com.polymarket.bot.enums.PositionSide;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calculates and updates trailing stops for positions.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class TrailingStopManager {

    private final TradingConfigProperties config;

    public BigDecimal calculateInitialStop(BigDecimal entryPrice, PositionSide side) {
        double pct = config.getPosition().getInitialStopPct();
        BigDecimal stopDistance = entryPrice.multiply(BigDecimal.valueOf(pct)).setScale(8, RoundingMode.HALF_UP);
        if (side == PositionSide.YES) {
            return entryPrice.subtract(stopDistance);
        } else {
            return entryPrice.add(stopDistance);
        }
    }

    public BigDecimal calculateTrailingStop(Position position, BigDecimal currentPrice) {
        BigDecimal existingStop = position.getTrailingStop();
        double unrealizedPnl = calculateUnrealizedPnl(position, currentPrice).doubleValue();
        double profitPct = position.getEntryPrice().doubleValue() * position.getSize().doubleValue() != 0
            ? unrealizedPnl / (position.getEntryPrice().doubleValue() * position.getSize().doubleValue())
            : 0;

        if (profitPct < config.getPosition().getMinProfitToTrail()) {
            return existingStop;
        }

        double trailPct = config.getPosition().getTrailingPct();
        if (position.getSide() == PositionSide.YES) {
            BigDecimal newStop = currentPrice.subtract(currentPrice.multiply(BigDecimal.valueOf(trailPct))).setScale(8, RoundingMode.HALF_UP);
            return existingStop.max(newStop);
        } else {
            BigDecimal newStop = currentPrice.add(currentPrice.multiply(BigDecimal.valueOf(trailPct))).setScale(8, RoundingMode.HALF_UP);
            return existingStop.min(newStop);
        }
    }

    public boolean isStopHit(Position position, BigDecimal currentPrice) {
        if (position.getSide() == PositionSide.YES) {
            return currentPrice.compareTo(position.getTrailingStop()) <= 0;
        } else {
            return currentPrice.compareTo(position.getTrailingStop()) >= 0;
        }
    }

    public BigDecimal calculateUnrealizedPnl(Position position, BigDecimal currentPrice) {
        if (position.getSide() == PositionSide.YES) {
            return currentPrice.subtract(position.getEntryPrice()).multiply(position.getSize()).setScale(2, RoundingMode.HALF_UP);
        } else {
            return position.getEntryPrice().subtract(currentPrice).multiply(position.getSize()).setScale(2, RoundingMode.HALF_UP);
        }
    }
}
