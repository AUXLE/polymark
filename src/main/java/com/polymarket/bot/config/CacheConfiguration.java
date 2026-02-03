package com.polymarket.bot.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Configuration for Caffeine in-memory caching.
 */
@Configuration
@EnableCaching
@Slf4j
public class CacheConfiguration {
    
    public static final String PRICES_CACHE = "prices";
    public static final String MARKETS_CACHE = "markets";
    public static final String POSITIONS_CACHE = "positions";
    public static final String USERS_CACHE = "users";
    public static final String PERFORMANCE_CACHE = "performance";
    
    @Bean
    public CacheManager cacheManager() {
        log.info("Initializing Caffeine cache manager");
        
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
            PRICES_CACHE,
            MARKETS_CACHE,
            POSITIONS_CACHE,
            USERS_CACHE,
            PERFORMANCE_CACHE
        );
        
        cacheManager.setCaffeine(defaultCacheBuilder());
        
        return cacheManager;
    }
    
    /**
     * Default cache configuration - returns builder (not built Cache)
     */
    private Caffeine<Object, Object> defaultCacheBuilder() {
        return Caffeine.newBuilder()
            .maximumSize(1000)
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .recordStats();
    }
}
