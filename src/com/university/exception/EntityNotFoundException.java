package com.university.exception;

public class EntityNotFoundException extends UniversityException {
    private static final long serialVersionUID = 1L;
    public EntityNotFoundException(String type, String id) {
        super(type + " not found: " + id);
    }
}
