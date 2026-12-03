package com.clientnest.crm.service;

/** Thrown when a role calls a function it is not allowed to use, or the system is locked. */
public class AccessDeniedException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public AccessDeniedException(String message) { super(message); }
}
