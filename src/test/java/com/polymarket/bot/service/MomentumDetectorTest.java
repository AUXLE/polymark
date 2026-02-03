package com.polymarket.bot.service;

import com.polymarket.bot.dto.MomentumSignal;
import com.polymarket.bot.entity.PricePoint;
import com.polymarket.bot.enums.Direction;
import com.polymarket.bot.repository.PriceHistoryRepository;
import com.polymarket.bot.service.momentum.MomentumDetector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Phase 4 integration tests for MomentumDetector (with H2 and test profile).
 */
@SpringBootTest
@ActiveProfiles("test")
class MomentumDetectorTest {

    @Autowired
    private MomentumDetector momentumDetector;
    @Autowired
    private PriceHistoryRepository priceHistoryRepository;

    private static final String MARKET_ID = "phase4-test-market";

    @BeforeEach
    void setUp() {
        priceHistoryRepository.deleteAll();
    }

    @Test
    void detectMomentum_noHistory_returnsEmpty() {
        Optional<MomentumSignal> signal = momentumDetector.detectMomentum(MARKET_ID);
        assertThat(signal).isEmpty();
    }

    @Test
    void detectMomentum_uptrendMeetsThreshold_returnsUpSignal() {
        createUptrendHistory(MARKET_ID, 30);
        Optional<MomentumSignal> signal = momentumDetector.detectMomentum(MARKET_ID);
        assertThat(signal).isPresent();
        assertThat(signal.get().getDirection()).isEqualTo(Direction.UP);
        assertThat(signal.get().getMarketId()).isEqualTo(MARKET_ID);
        assertThat(signal.get().getMomentum()).isGreaterThan(0);
    }

    private void createUptrendHistory(String marketId, int count) {
        Instant base = Instant.now().minusSeconds(3600);
        for (int i = 0; i < count; i++) {
            double price = 0.40 + i * (0.55 - 0.40) / (count - 1);
            PricePoint p = PricePoint.builder()
                .marketId(marketId)
                .price(BigDecimal.valueOf(price))
                .timestamp(base.plusSeconds(i * 120))
                .build();
            priceHistoryRepository.save(p);
        }
    }
}
