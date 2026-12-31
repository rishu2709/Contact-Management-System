package com.contactmanagement.exception;

/**
 * Thrown when trying to create or update a contact with an email that already exists.
 * Handled globally to return HTTP 409 Conflict.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
