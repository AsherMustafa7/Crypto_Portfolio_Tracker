package com.crypto.tracker.security;

import com.crypto.tracker.entity.User;
import com.crypto.tracker.exception.UnauthorizedAccessException;
import com.crypto.tracker.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticatedUserProviderTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthenticatedUserProvider authenticatedUserProvider;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void returnsCurrentUserAndUserIdWhenAuthenticated() {
        User user = new User("Asher Mustafa", "asher@example.com", "hashed-pass");
        user.setId(99L);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "asher@example.com",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))
                )
        );
        when(userRepository.findByEmail("asher@example.com")).thenReturn(Optional.of(user));

        assertEquals(user, authenticatedUserProvider.getCurrentUser());
        assertEquals(99L, authenticatedUserProvider.getCurrentUserId());
    }

    @Test
    void throwsUnauthorizedWhenSecurityContextIsEmpty() {
        assertThrows(UnauthorizedAccessException.class, () -> authenticatedUserProvider.getCurrentUser());
    }

    @Test
    void throwsUnauthorizedForAnonymousAuthentication() {
        SecurityContextHolder.getContext().setAuthentication(
                new AnonymousAuthenticationToken(
                        "key",
                        "anonymousUser",
                        List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS"))
                )
        );

        assertThrows(UnauthorizedAccessException.class, () -> authenticatedUserProvider.getCurrentUser());
    }

    @Test
    void throwsUnauthorizedWhenAuthenticatedUserMissingFromDatabase() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "ghost@example.com",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))
                )
        );
        when(userRepository.findByEmail("ghost@example.com")).thenReturn(Optional.empty());

        assertThrows(UnauthorizedAccessException.class, () -> authenticatedUserProvider.getCurrentUser());
    }
}
