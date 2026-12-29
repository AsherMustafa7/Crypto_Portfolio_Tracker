package com.crypto.tracker.service.impl;

import com.crypto.tracker.config.RedisConfig;
import com.crypto.tracker.service.OtpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/** Stores a single expiring password reset code per normalized email. */
@Service
public class OtpServiceImpl implements OtpService {
    private static final int MAX_ATTEMPTS = 5;
    private final SecureRandom random = new SecureRandom();
    private final RedisConfig config;
    private final StringRedisTemplate redis;
    private final Clock clock;

    // Replace the old code, reset its attempts and set expiry in one operation.
    private static final DefaultRedisScript<Long> ISSUE = new DefaultRedisScript<>("""
            redis.call('HSET', KEYS[1], 'code', ARGV[1], 'remaining', ARGV[2])
            return redis.call('EXPIRE', KEYS[1], ARGV[3])
            """, Long.class);

    // Redis executes the comparison and deletion atomically, even across servers.
    private static final DefaultRedisScript<Long> VERIFY = new DefaultRedisScript<>("""
            local code = redis.call('HGET', KEYS[1], 'code')
            if not code then return 0 end
            if code == ARGV[1] then return redis.call('DEL', KEYS[1]) end
            if redis.call('HINCRBY', KEYS[1], 'remaining', -1) <= 0 then
                redis.call('DEL', KEYS[1])
            end
            return 0
            """, Long.class);

    private record Entry(String code, Instant expiresAt, int remaining) {}
    private final ConcurrentHashMap<String, Entry> local = new ConcurrentHashMap<>();

    @Autowired
    public OtpServiceImpl(StringRedisTemplate redis, RedisConfig config) {
        this(redis, config, Clock.systemUTC());
    }

    // Tests can advance the clock without sleeping for five minutes.
    OtpServiceImpl(StringRedisTemplate redis, RedisConfig config, Clock clock) {
        this.redis = redis;
        this.config = config;
        this.clock = clock;
    }

    @Override
    public String generateOtp(String email) {
        String key = keyFor(email);
        String code = Integer.toString(100000 + random.nextInt(900000));
        if (config.isRedisEnabled()) {
            Long saved = redis.execute(ISSUE, List.of(key), code, Integer.toString(MAX_ATTEMPTS),
                    Long.toString(config.getOtpExpiration().toSeconds()));
            if (!Long.valueOf(1).equals(saved)) {
                throw new IllegalStateException("Unable to store password reset code");
            }
        } else {
            // APP_REDIS_ENABLED=false selects local storage for development.
            local.put(key, new Entry(code, clock.instant().plus(config.getOtpExpiration()), MAX_ATTEMPTS));
        }
        return code;
    }

    @Override
    public boolean verifyOtp(String email, String otp) {
        if (otp == null || !otp.matches("[0-9]{6}")) {
            return false;
        }
        String key = keyFor(email);
        if (config.isRedisEnabled()) {
            return Long.valueOf(1).equals(redis.execute(VERIFY, List.of(key), otp));
        }

        // computeIfPresent serializes competing requests for the same address.
        AtomicBoolean accepted = new AtomicBoolean();
        local.computeIfPresent(key, (ignored, entry) -> {
            if (!clock.instant().isBefore(entry.expiresAt())) {
                return null;
            }
            if (entry.code().equals(otp)) {
                accepted.set(true);
                return null;
            }
            return entry.remaining() <= 1 ? null
                    : new Entry(entry.code(), entry.expiresAt(), entry.remaining() - 1);
        });
        return accepted.get();
    }

    @Scheduled(fixedDelay = 60000)
    public void removeExpiredOtps() {
        Instant now = clock.instant();
        local.entrySet().removeIf(e -> !now.isBefore(e.getValue().expiresAt()));
    }

    private String keyFor(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        return "OTP:" + email.trim().toLowerCase(Locale.ROOT);
    }
}
