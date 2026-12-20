package com.interview.showcase.exception;

/** Thrown when a requested {@code Book}/{@code Author} id does not exist. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
