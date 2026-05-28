package com.mediconnect.M2.exception;

/**
 * Custom exception thrown when a requested resource (Patient, Doctor, or
 * Appointment) is not found.
 * Maps to HTTP 404 (Not Found) status code.
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Constructs a new ResourceNotFoundException with the specified detail message.
     * 
     * @param message the detail message explaining which resource was not found
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
