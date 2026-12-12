package com.university.exception;

/** Thrown when an operation is well-formed but violates a domain rule (e.g. course is full). */
public class BusinessRuleException extends UniversityException {
    private static final long serialVersionUID = 1L;
    public BusinessRuleException(String message) { super(message); }
}
