package com.polymarket.bot.config;

import io.micrometer.core.aop.TimedAspect;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.autoconfigure.metrics.MeterRegistryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for Spring Boot Actuator and Micrometer metrics.
 */
@Configuration
@Slf4j
public class ActuatorConfiguration {
    
    /**
     * Customize meter registry with common tags
     */
    @Bean
    public MeterRegistryCustomizer<MeterRegistry> metricsCommonTags() {
        log.info("Configuring Micrometer common tags");
        
        return registry -> registry.config()
            .commonTags(
                "application", "momentum-bot",
                "environment", "local"
            );
    }
    
    /**
     * Enable @Timed annotation support
     */
    @Bean
    public TimedAspect timedAspect(MeterRegistry registry) {
        log.info("Enabling @Timed annotation support");
        return new TimedAspect(registry);
    }
}
