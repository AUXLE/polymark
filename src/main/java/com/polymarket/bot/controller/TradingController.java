package com.polymarket.bot.controller;

import com.polymarket.bot.dto.MomentumSignal;
import com.polymarket.bot.service.TradingOrchestrator;
import com.polymarket.bot.service.position.PositionManager;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/trading")
@RequiredArgsConstructor
@Tag(name = "Trading", description = "Momentum detection and position APIs")
public class TradingController {

    private final TradingOrchestrator tradingOrchestrator;
    private final PositionManager positionManager;

    @GetMapping("/signals/{marketId}")
    @Operation(summary = "Detect momentum signal for a market")
    public ResponseEntity<MomentumSignal> getSignal(@PathVariable String marketId) {
        return tradingOrchestrator.scanMarket(marketId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.noContent().build());
    }

    @GetMapping("/positions")
    @Operation(summary = "List active positions for user")
    public List<com.polymarket.bot.entity.Position> listPositions(@RequestParam(defaultValue = "1") Long userId) {
        return positionManager.getActivePositions(userId);
    }

    @GetMapping("/positions/{id}")
    @Operation(summary = "Get position by ID")
    public ResponseEntity<com.polymarket.bot.entity.Position> getPosition(@PathVariable Long id) {
        return positionManager.getPosition(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}
