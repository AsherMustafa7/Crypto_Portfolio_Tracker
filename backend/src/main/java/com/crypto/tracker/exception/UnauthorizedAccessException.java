package com.crypto.tracker.exception;

/**
 * Thrown when authentication fails or a user tries to access an unauthorized resource.
 */
public class UnauthorizedAccessException extends RuntimeException {

    public UnauthorizedAccessException(String message) {
        super(message);
    }
}
