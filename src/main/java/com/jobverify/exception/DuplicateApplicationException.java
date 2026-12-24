package com.jobverify.exception;

// Thrown when an applicant tries to apply to the same job twice.
public class DuplicateApplicationException extends Exception {
    public DuplicateApplicationException(String message) {
        super(message);
    }
}
