package com.mediconnect.Prescription.dto;

import java.time.LocalDate;

public class AppointmentDTO {

    private Long id;
    private Long patientId;
    private String patientName;
    private LocalDate date;
    private String timeSlot;
    private String status;
    private Long doctorId;

    // --- Constructors ---

    public AppointmentDTO() {
    }

    public AppointmentDTO(Long id, Long patientId, String patientName, LocalDate date, String timeSlot, String status, Long doctorId) {
        this.id = id;
        this.patientId = patientId;
        this.patientName = patientName;
        this.date = date;
        this.timeSlot = timeSlot;
        this.status = status;
        this.doctorId = doctorId;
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
}