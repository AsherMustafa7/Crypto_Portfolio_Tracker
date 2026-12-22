package com.crypto.tracker.exception;

import com.crypto.tracker.dto.response.ApiErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.lang.reflect.Method;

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
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertNotNull(body.timestamp());
        assertEquals(404, body.status());
        assertEquals("Not Found", body.error());
        assertEquals("Holding not found", body.message());
        assertEquals("/api/holdings/99", body.path());
        assertNull(body.validationErrors());
    }

    @Test
    void handleDuplicateReturns409Conflict() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/auth/register");
        ResponseEntity<ApiErrorResponse> response = handler.handleDuplicate(
                new DuplicateResourceException("Email already exists"), request
        );

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(409, body.status());
        assertEquals("Conflict", body.error());
        assertEquals("Email already exists", body.message());
        assertEquals("/api/auth/register", body.path());
    }

    @Test
    void handleUnauthorizedReturns401() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/portfolio/summary");
        ResponseEntity<ApiErrorResponse> response = handler.handleUnauthorized(
                new UnauthorizedAccessException("Invalid token"), request
        );

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(401, body.status());
        assertEquals("Unauthorized", body.error());
        assertEquals("Invalid token", body.message());
    }

    @Test
    void handleBadRequestReturns400ForIllegalArgument() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/transactions");
        ResponseEntity<ApiErrorResponse> response = handler.handleBadRequest(
                new IllegalArgumentException("Insufficient coin balance for sell order"), request
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(400, body.status());
        assertEquals("Bad Request", body.error());
        assertEquals("Insufficient coin balance for sell order", body.message());
        assertEquals("/api/transactions", body.path());
    }

    @Test
    void handleValidationReturns400WithFieldErrorMap() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/holdings");
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "holdingRequest");
        bindingResult.addError(new FieldError("holdingRequest", "quantity", "Quantity must be greater than 0"));
        bindingResult.addError(new FieldError("holdingRequest", "avgBuyPrice", "Buy price is required"));

        Method dummyMethod = GlobalExceptionHandlerTest.class.getDeclaredMethod("dummyValidationTarget", String.class);
        MethodParameter parameter = new MethodParameter(dummyMethod, 0);
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(parameter, bindingResult);

        ResponseEntity<ApiErrorResponse> response = handler.handleValidation(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(400, body.status());
        assertEquals("Validation failed", body.message());
        assertNotNull(body.validationErrors());
        assertEquals(2, body.validationErrors().size());
        assertEquals("Quantity must be greater than 0", body.validationErrors().get("quantity"));
        assertEquals("Buy price is required", body.validationErrors().get("avgBuyPrice"));
    }

    @Test
    void handleGenericReturns500WithoutLeakingInternalDetails() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/prices");
        ResponseEntity<ApiErrorResponse> response = handler.handleGeneric(
                new RuntimeException("Sensitive DB connection string error"), request
        );

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(500, body.status());
        assertEquals("Internal Server Error", body.error());
        assertEquals("An unexpected error occurred", body.message());
        assertFalse(body.message().contains("Sensitive DB"));
    }

    @SuppressWarnings("unused")
    private void dummyValidationTarget(String input) {
    }
}
