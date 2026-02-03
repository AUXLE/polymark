package com.polymarket.bot.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

/**
 * Configuration properties for Polymarket API.
 */
@Configuration
@ConfigurationProperties(prefix = "polymarket.api")
@Data
@Validated
public class PolymarketApiProperties {
    
    @NotBlank
    private String baseUrl = "https://clob.polymarket.com";
    
    @Positive
    private int timeoutMs = 5000;
    
    private String apiKey;
    
    @Positive
    private int rateLimitPerSecond = 5;
    
    @NotNull
    private Boolean sandboxMode = true;
}
