package com.polymarket.bot.client;

import com.polymarket.bot.config.PolymarketApiProperties;
import com.polymarket.bot.config.WalletProperties;
import com.polymarket.bot.metrics.TradingMetricsService;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Client for Polymarket CLOB API (free for developers). Stub implementation for Phase 2.
 * Real implementation will use wallet (private key) to sign orders for buy/sell; no bank account.
 * See docs/API_AND_WALLET.md.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class PolymarketApiClient {

    private final PolymarketApiProperties apiProperties;
    private final WalletProperties walletProperties;
    private final TradingMetricsService metricsService;

    public Optional<BigDecimal> getMarketPrice(String marketId) {
        Timer.Sample sample = metricsService.startSignalDetectionTimer();
        try {
            if (apiProperties.getSandboxMode()) {
                log.debug("Sandbox: getMarketPrice for {}", marketId);
                return Optional.of(BigDecimal.valueOf(0.50));
            }
            // TODO: real HTTP call to Polymarket API
            return Optional.empty();
        } finally {
            metricsService.recordApiCallDuration(sample, "getMarketPrice", true);
        }
    }

    /**
     * Place buy/sell order. Stub: sandbox returns fake ID. Real impl will call CLOB API
     * and use walletProperties.getPrivateKey() to sign (no bank account; Polymarket uses USDC + wallet).
     */
    public Optional<String> placeOrder(String marketId, String side, BigDecimal price, BigDecimal size) {
        Timer.Sample sample = metricsService.startSignalDetectionTimer();
        try {
            if (apiProperties.getSandboxMode()) {
                log.debug("Sandbox: placeOrder {} {} @ {} size {} (wallet: {})", marketId, side, price, size,
                        walletProperties.getAddress() != null ? "set" : "dummy");
                return Optional.of("sandbox-order-" + System.currentTimeMillis());
            }
            // TODO: real CLOB POST using apiProperties.getBaseUrl(), walletProperties for signing
            return Optional.empty();
        } finally {
            metricsService.recordApiCallDuration(sample, "placeOrder", true);
        }
    }

    public Optional<String> getOrderStatus(String externalOrderId) {
        if (apiProperties.getSandboxMode()) {
            return Optional.of("FILLED");
        }
        return Optional.empty();
    }

    public boolean cancelOrder(String externalOrderId) {
        log.debug("Cancel order {}", externalOrderId);
        return true;
    }
}
