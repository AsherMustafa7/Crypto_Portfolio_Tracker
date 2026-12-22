package com.crypto.tracker.security;

import com.crypto.tracker.entity.User;
import com.crypto.tracker.exception.UnauthorizedAccessException;
import com.crypto.tracker.repository.UserRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Shared helper injected by downstream services (Holdings, Analytics, Alerts, Watchlist,
 * Transactions, Excel Import/Export) to safely resolve the currently authenticated User
 * from SecurityContextHolder without duplicating JWT logic.
 */
@Component
public class AuthenticatedUserProvider {

    private final UserRepository userRepository;

    public AuthenticatedUserProvider(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken
                || authentication.getName() == null) {
            throw new UnauthorizedAccessException("Authentication required to access this resource");
        }

        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedAccessException("Authenticated user account not found"));
    }

    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }
}
