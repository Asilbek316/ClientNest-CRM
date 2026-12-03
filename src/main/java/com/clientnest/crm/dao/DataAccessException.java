package com.clientnest.crm.dao;

/** Unchecked wrapper for SQL errors, so that upper layers do not depend on JDBC types. */
public class DataAccessException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DataAccessException(String message, Throwable cause) { super(message, cause); }
}
