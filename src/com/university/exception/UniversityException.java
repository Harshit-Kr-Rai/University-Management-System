package com.university.exception;

/** Root of all application-specific (unchecked) exceptions. */
public class UniversityException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public UniversityException(String message) { super(message); }
    public UniversityException(String message, Throwable cause) { super(message, cause); }
}
