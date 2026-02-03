package com.polymarket.bot.service;

import com.polymarket.bot.config.TradingConfigProperties;
import com.polymarket.bot.entity.Position;
import com.polymarket.bot.enums.PositionSide;
import com.polymarket.bot.enums.PositionStatus;
import com.polymarket.bot.service.position.TrailingStopManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Phase 4 unit tests for TrailingStopManager.
 */
class TrailingStopManagerTest {

    private TrailingStopManager trailingStopManager;

    @BeforeEach
    void setUp() {
        TradingConfigProperties config = new TradingConfigProperties();
        config.getPosition().setInitialStopPct(0.03);
        config.getPosition().setTrailingPct(0.02);
        config.getPosition().setMinProfitToTrail(0.01);
        trailingStopManager = new TrailingStopManager(config);
    }

    @Test
    void calculateInitialStop_yesSide_returnsBelowEntry() {
        BigDecimal entry = new BigDecimal("0.50");
        BigDecimal stop = trailingStopManager.calculateInitialStop(entry, PositionSide.YES);
        assertThat(stop).isLessThan(entry);
        assertThat(stop).isEqualByComparingTo(new BigDecimal("0.485"));
    }

    @Test
    void calculateInitialStop_noSide_returnsAboveEntry() {
        BigDecimal entry = new BigDecimal("0.50");
        BigDecimal stop = trailingStopManager.calculateInitialStop(entry, PositionSide.NO);
        assertThat(stop).isGreaterThan(entry);
        assertThat(stop).isEqualByComparingTo(new BigDecimal("0.515"));
    }

    @Test
    void isStopHit_yesSide_priceBelowStop_returnsTrue() {
        Position p = position(PositionSide.YES, new BigDecimal("0.50"), new BigDecimal("0.48"));
        assertThat(trailingStopManager.isStopHit(p, new BigDecimal("0.47"))).isTrue();
    }

    @Test
    void isStopHit_yesSide_priceAboveStop_returnsFalse() {
        Position p = position(PositionSide.YES, new BigDecimal("0.50"), new BigDecimal("0.48"));
        assertThat(trailingStopManager.isStopHit(p, new BigDecimal("0.49"))).isFalse();
    }

    @Test
    void calculateUnrealizedPnl_yesSide_profitWhenPriceUp() {
        Position p = position(PositionSide.YES, new BigDecimal("0.50"), new BigDecimal("0.48"));
        p.setSize(new BigDecimal("10"));
        BigDecimal pnl = trailingStopManager.calculateUnrealizedPnl(p, new BigDecimal("0.55"));
        assertThat(pnl).isEqualByComparingTo(new BigDecimal("0.50"));
    }

    private static Position position(PositionSide side, BigDecimal entryPrice, BigDecimal trailingStop) {
        Position p = new Position();
        p.setSide(side);
        p.setEntryPrice(entryPrice);
        p.setTrailingStop(trailingStop);
        p.setSize(BigDecimal.ONE);
        p.setEntryTime(Instant.now());
        p.setStatus(PositionStatus.ACTIVE);
        return p;
    }
}
