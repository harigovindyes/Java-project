package com.jobverify.exception;

// Wraps unexpected JDBC / database failures so UI shows a friendly message.
public class DatabaseException extends Exception {
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }

    public DatabaseException(String message) {
        super(message);
    }
}
