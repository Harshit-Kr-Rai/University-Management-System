package com.university.exception;

/** Thrown when reading from or writing to the data files fails. */
public class DataStorageException extends UniversityException {
    private static final long serialVersionUID = 1L;
    public DataStorageException(String message, Throwable cause) { super(message, cause); }
    public DataStorageException(String message) { super(message); }
}
