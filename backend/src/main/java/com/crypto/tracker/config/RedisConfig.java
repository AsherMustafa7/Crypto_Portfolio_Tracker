package com.crypto.tracker.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/** Redis and local OTP storage share the same validity period. */
@Configuration(proxyBeanMethods = false)
public class RedisConfig {
    private final boolean redisEnabled;
    private final Duration otpExpiration;

    public RedisConfig(@Value("${app.redis.enabled:true}") boolean redisEnabled,
                       @Value("${app.redis.otp-expiration-seconds:300}") long seconds) {
        if (seconds <= 0) {
            throw new IllegalArgumentException("OTP expiration must be positive");
        }
        this.redisEnabled = redisEnabled;
        this.otpExpiration = Duration.ofSeconds(seconds);
    }

    public boolean isRedisEnabled() {
        return redisEnabled;
    }

    public Duration getOtpExpiration() {
        return otpExpiration;
    }
}
