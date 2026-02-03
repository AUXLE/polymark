package com.polymarket.bot;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

import lombok.extern.slf4j.Slf4j;

/**
 * Main application class for Polymarket Momentum Bot.
 *
 * This bot detects directional price momentum in prediction markets
 * and executes automated trades with dynamic trailing stops.
 *
 * Loads variables from .env in project root (if present) into system properties
 * so application-local.yml placeholders are resolved.
 *
 * @author Polymarket Bot Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableCaching
@EnableScheduling
@EnableAsync
@ConfigurationPropertiesScan
@Slf4j
public class PolymarketBotApplication {

    public static void main(String[] args) {
        try {
            loadEnvFile();
            log.info("Starting Polymarket Momentum Bot...");
            SpringApplication.run(PolymarketBotApplication.class, args);
            log.info("Polymarket Momentum Bot started successfully!");
        } catch (Exception e) {
            log.error("Failed to start Polymarket Momentum Bot", e);
            System.exit(1);
        }
    }

    /**
     * Load .env file from working directory into system properties.
     * Spring Boot will then resolve ${VAR} in application.yml from these.
     */
    private static void loadEnvFile() {
        try {
            Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .systemProperties()
                .load();
            log.debug("Loaded variables from .env into system properties");
        } catch (Exception e) {
            log.debug("No .env file or error loading it: {}", e.getMessage());
        }
    }
}
