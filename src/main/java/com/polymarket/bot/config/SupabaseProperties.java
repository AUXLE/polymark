package com.polymarket.bot.config;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

/**
 * Configuration properties for Supabase.
 */
@Configuration
@ConfigurationProperties(prefix = "supabase")
@Data
@Validated
public class SupabaseProperties {
    
    @NotBlank
    private String url;
    
    @NotBlank
    private String anonKey;
    
    @NotBlank
    private String serviceRoleKey;
}
