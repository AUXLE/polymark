package com.polymarket.bot.controller;

import com.polymarket.bot.dto.MomentumSignal;
import com.polymarket.bot.entity.Position;
import com.polymarket.bot.metrics.TradingMetricsService;
import com.polymarket.bot.service.TradingOrchestrator;
import com.polymarket.bot.service.position.PositionManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Phase 4 integration tests for TradingController.
 */
@WebMvcTest(TradingController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class TradingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TradingOrchestrator tradingOrchestrator;
    @MockBean
    private PositionManager positionManager;
    @MockBean
    private TradingMetricsService tradingMetricsService;

    @Test
    void getSignal_whenSignalPresent_returns200AndJson() throws Exception {
        MomentumSignal signal = MomentumSignal.builder()
            .marketId("m1")
            .direction(com.polymarket.bot.enums.Direction.UP)
            .momentum(0.05)
            .price(BigDecimal.valueOf(0.55))
            .timestamp(Instant.now())
            .build();
        when(tradingOrchestrator.scanMarket(eq("m1"))).thenReturn(Optional.of(signal));

        mockMvc.perform(get("/api/v1/trading/signals/m1").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.marketId").value("m1"))
            .andExpect(jsonPath("$.direction").value("UP"));
    }

    @Test
    void getSignal_whenNoSignal_returns204() throws Exception {
        when(tradingOrchestrator.scanMarket(eq("m2"))).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/trading/signals/m2"))
            .andExpect(status().isNoContent());
    }

    @Test
    void listPositions_returns200AndArray() throws Exception {
        when(positionManager.getActivePositions(anyLong())).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/trading/positions").param("userId", "1"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getPosition_whenNotFound_returns404() throws Exception {
        when(positionManager.getPosition(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/trading/positions/999"))
            .andExpect(status().isNotFound());
    }
}
