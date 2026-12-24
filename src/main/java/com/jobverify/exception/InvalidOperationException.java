package com.jobverify.exception;

// Thrown when an operation is not allowed in the current state
// (e.g. approving an already-decided application).
public class InvalidOperationException extends Exception {
    public InvalidOperationException(String message) {
        super(message);
    }
}
