package com.crypto.tracker.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures SpringDoc OpenAPI / Swagger UI with Bearer JWT authentication support.
 * Accessible at /swagger-ui.html.
 */
@Configuration
public class OpenApiConfig {

    private static final String BEARER_SCHEME = "BearerAuth";

    @Bean
    public OpenAPI cryptoPortfolioOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Crypto Portfolio Tracker API")
                        .version("1.0.0")
                        .description("Full-stack REST API for managing cryptocurrency holdings, live CoinGecko prices, BigDecimal P&L analytics, target price alerts, watchlist, and Excel import/export.")
                        .contact(new Contact().name("Team A — Crypto Portfolio Tracker")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME))
                .components(new Components()
                        .addSecuritySchemes(BEARER_SCHEME, new SecurityScheme()
                                .name(BEARER_SCHEME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
