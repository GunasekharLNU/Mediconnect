package com.mediconnect.Prescription.dto;

public class MedicineFrequencyDto {
    private String medicineName;
    private String frequency;

    public MedicineFrequencyDto() {}

    public MedicineFrequencyDto(String medicineName, String frequency) {
        this.medicineName = medicineName;
        this.frequency = frequency;
    }

    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }

    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }
}
