package com.crypto.tracker.exception;

import com.crypto.tracker.dto.response.ApiErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleNotFoundReturns404WithStandardizedBody() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/holdings/99");
        ResponseEntity<ApiErrorResponse> response = handler.handleNotFound(
                new ResourceNotFoundException("Holding not found"), request
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().status());
        assertEquals("Holding not found", response.getBody().message());
        assertEquals("/api/holdings/99", response.getBody().path());
    }

    @Test
    void handleDuplicateReturns409Conflict() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/auth/register");
        ResponseEntity<ApiErrorResponse> response = handler.handleDuplicate(
                new DuplicateResourceException("Email already exists"), request
        );

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(409, response.getBody().status());
        assertEquals("Email already exists", response.getBody().message());
    }

    @Test
    void handleUnauthorizedReturns401() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/portfolio/summary");
        ResponseEntity<ApiErrorResponse> response = handler.handleUnauthorized(
                new UnauthorizedAccessException("Invalid token"), request
        );

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(401, response.getBody().status());
    }
}
