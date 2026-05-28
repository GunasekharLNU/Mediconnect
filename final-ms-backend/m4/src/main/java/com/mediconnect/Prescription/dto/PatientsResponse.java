package com.mediconnect.Prescription.dto;

public class PatientsResponse {

    private Long appointmentId; // Renamed to camelCase for Java standards
    private Long patientId;
    private String patientName;
    private boolean prescriptionExists;

    // Parameterized Constructor
    public PatientsResponse(Long appointmentId, Long patientId, String patientName, boolean prescriptionExists) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.patientName = patientName;
        this.prescriptionExists = prescriptionExists;
    }

    // --- Getters and Setters ---

    public Long getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Long appointmentId) {
        this.appointmentId = appointmentId;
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

    public boolean isPrescriptionExists() {
        return prescriptionExists;
    }

    public void setPrescriptionExists(boolean prescriptionExists) {
        this.prescriptionExists = prescriptionExists;
    }
}