package com.polymarket.bot.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuration for OpenAPI/Swagger documentation.
 */
@Configuration
@Slf4j
public class OpenApiConfiguration {
    
    @Bean
    public OpenAPI customOpenAPI() {
        log.info("Configuring OpenAPI documentation");
        
        return new OpenAPI()
            .info(new Info()
                .title("Polymarket Momentum Bot API")
                .version("1.0.0")
                .description("""
                    Algorithmic trading bot for Polymarket prediction markets.
                    
                    ## Features
                    - Momentum detection with multi-timeframe analysis
                    - Automated position management with trailing stops
                    - Real-time monitoring and metrics
                    - Risk management and position limits
                    
                    ## Strategy
                    The bot detects directional price momentum using the formula:
                    M = price(t) - price(t-k)
                    
                    Trades are executed when momentum exceeds threshold with sufficient
                    persistence and acceptable volatility.
                    """)
                .contact(new Contact()
                    .name("Polymarket Bot Team")
                    .email("support@example.com"))
                .license(new License()
                    .name("MIT License")
                    .url("https://opensource.org/licenses/MIT")))
            .servers(List.of(
                new Server()
                    .url("http://localhost:8080")
                    .description("Local Development Server")
            ));
    }
}
