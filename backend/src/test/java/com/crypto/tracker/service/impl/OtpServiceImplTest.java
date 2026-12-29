package com.crypto.tracker.service.impl;

import com.crypto.tracker.config.RedisConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Exercise local storage with a controlled clock and Redis on a dedicated test port. */
class OtpServiceImplTest {
    private final Clock clock = mock(Clock.class);
    private final String email = "user@example.com";
    private final OtpServiceImpl service = new OtpServiceImpl(
            mock(StringRedisTemplate.class), new RedisConfig(false, 300), clock);

    OtpServiceImplTest() {
        when(clock.instant()).thenReturn(Instant.EPOCH);
    }

    @Test
    void normalizesEmailAndIssuesSixDigits() {
        String code = service.generateOtp(" USER@example.com ");
        assertTrue(code.matches("[0-9]{6}"));
        assertTrue(service.verifyOtp(email, code));
    }

    @Test
    void preventsReplay() {
        String code = service.generateOtp(email);
        assertTrue(service.verifyOtp(email, code));
        assertFalse(service.verifyOtp(email, code));
    }

    @Test
    void onlyOneConcurrentRequestSucceeds() {
        String code = service.generateOtp(email);
        assertEquals(1, IntStream.range(0, 10).parallel().filter(i -> service.verifyOtp(email, code)).count());
    }

    @Test
    void expiresAtFiveMinutes() {
        String code = service.generateOtp(email);
        when(clock.instant()).thenReturn(Instant.EPOCH.plusSeconds(300));
        assertFalse(service.verifyOtp(email, code));
    }

    @Test
    void acceptsJustBeforeExpiry() {
        String code = service.generateOtp(email);
        when(clock.instant()).thenReturn(Instant.EPOCH.plusSeconds(299));
        assertTrue(service.verifyOtp(email, code));
    }

    @Test
    void invalidatesAfterFiveWrongCodes() {
        String code = service.generateOtp(email);
        for (int i = 0; i < 5; i++) {
            assertFalse(service.verifyOtp(email, "000000"));
        }
        assertFalse(service.verifyOtp(email, code));
    }

    @Test
    void isolatesAccounts() {
        String code = service.generateOtp(email);
        assertFalse(service.verifyOtp("another@example.com", code));
        assertTrue(service.verifyOtp(email, code));
    }

    @Test
    void rejectsMalformedInput() {
        assertThrows(IllegalArgumentException.class, () -> service.generateOtp(" "));
        assertFalse(service.verifyOtp(email, null));
        assertFalse(service.verifyOtp(email, "abc123"));
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "B3_TEST_REDIS_PORT", matches = "[0-9]+")
    void redisExpiryAttemptsAndAtomicConsumption() {
        var factory = new LettuceConnectionFactory("127.0.0.1", Integer.parseInt(System.getenv("B3_TEST_REDIS_PORT")));
        factory.afterPropertiesSet();
        try {
            var redis = new StringRedisTemplate(factory);
            var real = new OtpServiceImpl(redis, new RedisConfig(true, 300));
            String address = UUID.randomUUID() + "@example.com";
            String key = "OTP:" + address;
            String first = real.generateOtp(address);
            long ttl = redis.getExpire(key);
            assertTrue(ttl > 0 && ttl <= 300);
            for (int i = 0; i < 5; i++) {
                assertFalse(real.verifyOtp(address, "000000"));
            }
            assertFalse(real.verifyOtp(address, first));
            String code = real.generateOtp(address);
            assertEquals(1, IntStream.range(0, 5).parallel().filter(i -> real.verifyOtp(address, code)).count());
            assertFalse(redis.hasKey(key));
        } finally {
            factory.destroy();
        }
    }
}
