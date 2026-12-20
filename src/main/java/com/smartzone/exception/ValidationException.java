package com.smartzone.exception;

import java.util.Map;

/** Thrown by services when input is invalid. Maps a field name to a message key. */
public class ValidationException extends RuntimeException {
    private final Map<String, String> errors;

    public ValidationException(Map<String, String> errors) {
        super("Validation failed: " + errors);
        this.errors = errors;
    }

    public Map<String, String> getErrors() { return errors; }
}
