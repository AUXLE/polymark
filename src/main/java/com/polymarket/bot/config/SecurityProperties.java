package com.polymarket.bot.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

/**
 * Configuration properties for security settings.
 */
@Configuration
@ConfigurationProperties(prefix = "security")
@Data
@Validated
public class SecurityProperties {
    
    private Jwt jwt = new Jwt();
    
    @Data
    public static class Jwt {
        
        @NotBlank
        private String secret;
        
        @Positive
        private long expirationMs = 86400000;  // 24 hours
    }
}
