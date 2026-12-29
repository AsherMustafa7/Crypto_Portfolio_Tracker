package com.crypto.tracker.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

/** Check Spring property binding and invalid TTL values. */
class RedisConfigTest {
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(RedisConfig.class);

    @Test
    void defaultsToRedis() {
        runner.run(ctx -> assertTrue(ctx.getBean(RedisConfig.class).isRedisEnabled()));
    }

    @Test
    void defaultsToFiveMinutes() {
        runner.run(ctx -> assertEquals(Duration.ofMinutes(5), ctx.getBean(RedisConfig.class).getOtpExpiration()));
    }

    @Test
    void supportsLocalStorage() {
        runner.withPropertyValues("app.redis.enabled=false")
                .run(ctx -> assertFalse(ctx.getBean(RedisConfig.class).isRedisEnabled()));
    }

    @Test
    void customValidity() {
        runner.withPropertyValues("app.redis.otp-expiration-seconds=60")
                .run(ctx -> assertEquals(Duration.ofMinutes(1), ctx.getBean(RedisConfig.class).getOtpExpiration()));
    }

    @Test
    void rejectsZero() {
        assertThrows(IllegalArgumentException.class, () -> new RedisConfig(true, 0));
    }

    @Test
    void rejectsNegative() {
        assertThrows(IllegalArgumentException.class, () -> new RedisConfig(false, -1));
    }
}
