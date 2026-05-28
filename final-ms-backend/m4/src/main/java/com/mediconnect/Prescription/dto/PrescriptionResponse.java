package com.mediconnect.Prescription.dto;

import java.util.List;

public class PrescriptionResponse {

    private Long id;
    private String patientName;
    private String appointmentDate;
    private String remarks;
    private String status;
    private List<PrescriptionItemDetail> items;

    // --- Inner DTO for Item Details ---
    public static class PrescriptionItemDetail {
        private String medicineName;
        private String frequency;

        public PrescriptionItemDetail(String medicineName, String frequency) {
            this.medicineName = medicineName;
            this.frequency = frequency;
        }

        // Getters
        public String getMedicineName() { return medicineName; }
        public String getFrequency() { return frequency; }
    }

    // --- Constructor ---
    public PrescriptionResponse(Long id, String patientName,String status,
                                String appointmentDate, String remarks,
                                List<PrescriptionItemDetail> items) {
        this.id = id;
        this.patientName = patientName;
        this.status =status;
        this.appointmentDate = appointmentDate;
        this.remarks = remarks;
        this.items = items;
    }

    // --- Getters (Essential for JSON/Swagger) ---
    public Long getId() { return id; }
    public String getPatientName() { return patientName; }
    public String getStatus(){return status;}
    public String getAppointmentDate() { return appointmentDate; }
    public String getRemarks() { return remarks; }
    public List<PrescriptionItemDetail> getItems() { return items; }
}