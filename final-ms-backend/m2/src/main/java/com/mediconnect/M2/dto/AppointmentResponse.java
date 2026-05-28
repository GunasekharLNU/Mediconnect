package com.mediconnect.M2.dto;

import java.time.LocalDate;

public class AppointmentResponse {
    private Long id;
    private Long patientId;
    private String patientName;
    private LocalDate date;
    private String timeSlot;
    private String status;
    private Long doctorId;
    private String doctorName;
    private String doctorSpecialization;
    private String mode;

    public AppointmentResponse() {}

    public AppointmentResponse(Long id,
                               Long patientId,
                               String patientName,
                               LocalDate date,
                               String timeSlot,
                               String status,
                               Long doctorId,
                               String doctorName,
                               String doctorSpecialization,
                               String mode) {
        this.id = id;
        this.patientId = patientId;
        this.patientName = patientName;
        this.date = date;
        this.timeSlot = timeSlot;
        this.status = status;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.doctorSpecialization = doctorSpecialization;
        this.mode = mode;
    }

    /**
     * Convenience overload used by callers that do not have doctor name/specialization available.
     * Falls back to null for those optional fields.
     */
    public AppointmentResponse(Long id,
                               Long patientId,
                               String patientName,
                               LocalDate date,
                               String timeSlot,
                               String status,
                               Long doctorId,
                               String mode) {
        this(id, patientId, patientName, date, timeSlot, status, doctorId, null, null, mode);
    }

    // --- Getters and Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getDoctorSpecialization() {
        return doctorSpecialization;
    }

    public void setDoctorSpecialization(String doctorSpecialization) {
        this.doctorSpecialization = doctorSpecialization;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }
}