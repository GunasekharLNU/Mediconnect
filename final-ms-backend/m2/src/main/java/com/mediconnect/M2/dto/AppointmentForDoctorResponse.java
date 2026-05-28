package com.mediconnect.M2.dto;

public class AppointmentForDoctorResponse {
    private Long appointmentId;
    private String patientName;
    private String appointmentDate;
    private String timeSlot;
    private String mode;
    private String status;

    // Default Constructor
    public AppointmentForDoctorResponse() {
    }

    // Parameterized Constructor
    public AppointmentForDoctorResponse(String patientName, String appointmentDate, String timeSlot, String mode, String status,Long appointmentId ) {
        this.patientName = patientName;
        this.appointmentDate = appointmentDate;
        this.timeSlot = timeSlot;
        this.mode = mode;
        this.status = status;
        this.appointmentId = appointmentId;
    }

    // --- Getters and Setters ---
    public void setAppointmentId(Long appointmentId){
        this.appointmentId = appointmentId;
    }
    public Long getAppointmentId(){
        return appointmentId;
    }
    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(String appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}