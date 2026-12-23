package com.crypto.tracker.security;

import com.crypto.tracker.entity.User;
import com.crypto.tracker.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    @Test
    void loadUserByUsernameAddsRolePrefixWhenMissing() {
        User user = new User("Asher Mustafa", "asher@example.com", "$2a$10$hash");
        user.setRole("USER");
        when(userRepository.findByEmail("asher@example.com")).thenReturn(Optional.of(user));

        UserDetails details = userDetailsService.loadUserByUsername("asher@example.com");

        assertEquals("asher@example.com", details.getUsername());
        assertEquals("$2a$10$hash", details.getPassword());
        assertTrue(details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    @Test
    void loadUserByUsernameDoesNotDuplicateExistingRolePrefix() {
        User admin = new User("Admin", "admin@example.com", "$2a$10$hash");
        admin.setRole("ROLE_ADMIN");
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));

        UserDetails details = userDetailsService.loadUserByUsername("admin@example.com");

        assertTrue(details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void loadUserByUsernameThrowsWhenEmailNotFound() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("missing@example.com"));
    }
}
