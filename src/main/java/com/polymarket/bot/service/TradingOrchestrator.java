package com.polymarket.bot.service;

import com.polymarket.bot.dto.MomentumSignal;
import com.polymarket.bot.service.momentum.MomentumDetector;
import com.polymarket.bot.service.position.PositionManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Orchestrates signal detection and position management.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class TradingOrchestrator {

    private final MomentumDetector momentumDetector;
    private final PositionManager positionManager;

    public Optional<MomentumSignal> scanMarket(String marketId) {
        return momentumDetector.detectMomentum(marketId);
    }

    public List<MomentumSignal> scanMarkets(List<String> marketIds) {
        List<MomentumSignal> signals = new ArrayList<>();
        for (String marketId : marketIds) {
            momentumDetector.detectMomentum(marketId).ifPresent(signals::add);
        }
        return signals;
    }
}
