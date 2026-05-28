package com.mediconnect.M2.exception;

/**
 * Custom exception thrown when there is a scheduling conflict for an
 * appointment.
 * For example, when a doctor already has an appointment at the requested time
 * slot.
 * Maps to HTTP 409 (Conflict) status code.
 */
public class AppointmentConflictException extends RuntimeException {

    /**
     * Constructs a new AppointmentConflictException with the specified detail
     * message.
     * 
     * @param message the detail message explaining the conflict
     */
    public AppointmentConflictException(String message) {
        super(message);
    }
}
