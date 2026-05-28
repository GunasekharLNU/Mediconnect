package com.mediconnect.M2.exception;

/**
 * Custom exception thrown when appointment request data is invalid.
 * Maps to HTTP 400 (Bad Request) status code.
 */
public class InvalidAppointmentException extends RuntimeException {

    /**
     * Constructs a new InvalidAppointmentException with the specified detail
     * message.
     * 
     * @param message the detail message explaining what data is invalid
     */
    public InvalidAppointmentException(String message) {
        super(message);
    }
}

