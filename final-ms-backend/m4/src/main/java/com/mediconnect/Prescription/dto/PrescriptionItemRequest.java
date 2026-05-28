package com.mediconnect.Prescription.dto;

public class PrescriptionItemRequest {

    private Long medicineId;
    private String frequency; // e.g., "1-0-1" or "Twice a day"

    // --- Constructors ---
    public PrescriptionItemRequest() {}

    public PrescriptionItemRequest(Long medicineId, String frequency) {
        this.medicineId = medicineId;
        this.frequency = frequency;
    }

    // --- Getters and Setters ---

    public Long getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(Long medicineId) {
        this.medicineId = medicineId;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }
}






