package com.mediconnect.Prescription.dto;


import java.util.List;

public class SavePrescriptionRequest {

    private Long patientId;
    private Long appointmentId;
    private String remarks;
    private List<PrescriptionItemRequest> items;

    // --- Inner DTO for Items ---
    public static class PrescriptionItemRequest {
        private Long medicineId;
        private String frequency;

        // Getters and Setters
        public Long getMedicineId() { return medicineId; }
        public void setMedicineId(Long medicineId) { this.medicineId = medicineId; }
        public String getFrequency() { return frequency; }
        public void setFrequency(String frequency) { this.frequency = frequency; }
    }

    // --- Getters and Setters for Main Request ---
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }


    public Long getAppointmentId() { return appointmentId; }
    public void setAppointmentId(Long appointmentId) { this.appointmentId = appointmentId; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }


    public List<PrescriptionItemRequest> getItems() { return items; }
    public void setItems(List<PrescriptionItemRequest> items) { this.items = items; }
}