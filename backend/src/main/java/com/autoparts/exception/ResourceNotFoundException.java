package com.autoparts.exception;

/** Thrown when something (product, order...) cannot be found. Becomes HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
