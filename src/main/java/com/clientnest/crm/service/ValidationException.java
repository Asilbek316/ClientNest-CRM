package com.clientnest.crm.service;

/** Thrown when user input breaks a business rule. The message is shown to the user. */
public class ValidationException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ValidationException(String message) { super(message); }
}
