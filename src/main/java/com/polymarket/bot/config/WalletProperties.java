package com.polymarket.bot.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for wallet settings.
 */
@Configuration
@ConfigurationProperties(prefix = "wallet")
@Data
public class WalletProperties {
    
    private String privateKey;
    
    private String address;
}
