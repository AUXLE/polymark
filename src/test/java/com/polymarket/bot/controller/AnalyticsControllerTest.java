package com.polymarket.bot.controller;

import com.polymarket.bot.metrics.TradingMetricsService;
import com.polymarket.bot.repository.PerformanceMetricsRepository;
import com.polymarket.bot.repository.PositionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Phase 4 integration tests for AnalyticsController.
 */
@WebMvcTest(AnalyticsController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class AnalyticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PositionRepository positionRepository;
    @MockBean
    private PerformanceMetricsRepository performanceMetricsRepository;
    @MockBean
    private TradingMetricsService tradingMetricsService;

    @Test
    void getPerformance_returns200AndSummary() throws Exception {
        when(positionRepository.calculateTotalRealizedPnl(eq(1L), any())).thenReturn(BigDecimal.ZERO);
        when(positionRepository.calculateTotalUnrealizedPnl(eq(1L), any())).thenReturn(BigDecimal.ZERO);

        mockMvc.perform(get("/api/v1/analytics/performance").param("userId", "1"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.userId").value(1))
            .andExpect(jsonPath("$.totalPnl").exists());
    }

    @Test
    void getPerformanceHistory_returns200AndArray() throws Exception {
        when(performanceMetricsRepository.findByUserIdOrderByPeriodStartDesc(1L)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/v1/analytics/performance/history").param("userId", "1"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$").isArray());
    }
}
