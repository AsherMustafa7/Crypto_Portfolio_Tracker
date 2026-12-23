package com.crypto.tracker.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void constructorSetsFieldsAndDefaultRole() {
        User user = new User("Asher Mustafa", "asher@example.com", "hashed-pass");

        assertEquals("Asher Mustafa", user.getFullName());
        assertEquals("asher@example.com", user.getEmail());
        assertEquals("hashed-pass", user.getPasswordHash());
        assertEquals("USER", user.getRole());
        assertNull(user.getId());
        assertNull(user.getCreatedAt());
    }

    @Test
    void onCreateInitializesCreatedAtAndNormalizesBlankRole() {
        User user = new User();
        user.setRole("   ");

        user.onCreate();

        assertNotNull(user.getCreatedAt());
        assertEquals("USER", user.getRole());
    }

    @Test
    void onCreatePreservesExplicitCreatedAtAndCustomRole() {
        User user = new User();
        LocalDateTime fixedTime = LocalDateTime.of(2026, 12, 1, 10, 30);
        user.setCreatedAt(fixedTime);
        user.setRole("ADMIN");

        user.onCreate();

        assertEquals(fixedTime, user.getCreatedAt());
        assertEquals("ADMIN", user.getRole());
    }

    @Test
    void settersAndGettersRoundTripAllProperties() {
        User user = new User();
        LocalDateTime now = LocalDateTime.now();

        user.setId(42L);
        user.setFullName("Deepanwitha");
        user.setEmail("deepanwitha@example.com");
        user.setPasswordHash("bcrypt-hash");
        user.setRole("USER");
        user.setCreatedAt(now);

        assertEquals(42L, user.getId());
        assertEquals("Deepanwitha", user.getFullName());
        assertEquals("deepanwitha@example.com", user.getEmail());
        assertEquals("bcrypt-hash", user.getPasswordHash());
        assertEquals("USER", user.getRole());
        assertEquals(now, user.getCreatedAt());
    }
}
