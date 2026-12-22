package com.crypto.tracker.exception;

/**
 * Thrown when attempting to create a duplicate resource (e.g., email or watchlist item).
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
