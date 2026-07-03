package com.infosys.library_management.exception;

/**
 * Custom exception thrown when a resource already exists (e.g. duplicate title).
 * This maps to HTTP Status 409 Conflict.
 */
public class DuplicateResourceException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DuplicateResourceException(String message) {
        super(message);
    }
}
