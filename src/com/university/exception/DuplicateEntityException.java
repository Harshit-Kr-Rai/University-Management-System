package com.university.exception;

public class DuplicateEntityException extends UniversityException {
    private static final long serialVersionUID = 1L;
    public DuplicateEntityException(String message) { super(message); }
}
