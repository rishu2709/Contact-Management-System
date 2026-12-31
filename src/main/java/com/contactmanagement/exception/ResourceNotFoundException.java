package com.contactmanagement.exception;

/**
 * Thrown when a requested contact cannot be found in the database.
 * Handled globally to return HTTP 404 Not Found.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
