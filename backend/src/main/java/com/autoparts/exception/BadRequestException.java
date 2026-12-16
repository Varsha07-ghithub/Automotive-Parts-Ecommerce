package com.autoparts.exception;

/** Thrown when the request is not acceptable (e.g. not enough stock). Becomes HTTP 400. */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
