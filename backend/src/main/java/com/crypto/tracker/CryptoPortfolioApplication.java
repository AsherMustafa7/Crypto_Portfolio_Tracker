package com.crypto.tracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point for the Crypto Portfolio Tracker Spring Boot backend.
 * Enables @Scheduled for CoinGecko price syncing and @Async for email delivery.
 */
@SpringBootApplication
@EnableScheduling
@EnableAsync
public class CryptoPortfolioApplication {

    public static void main(String[] args) {
        SpringApplication.run(CryptoPortfolioApplication.class, args);
    }
}
