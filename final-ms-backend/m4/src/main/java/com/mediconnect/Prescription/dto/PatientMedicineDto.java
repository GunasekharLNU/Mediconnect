package com.mediconnect.Prescription.dto;

import java.util.List;

public class PatientMedicineDto {
    private String patientName;
    private String remarks;
    private List<MedicineFrequencyDto> medicines;

    public PatientMedicineDto() {}

    public PatientMedicineDto(String patientName, String remarks, List<MedicineFrequencyDto> medicines) {
        this.patientName = patientName;
        this.remarks = remarks;
        this.medicines = medicines;
    }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public List<MedicineFrequencyDto> getMedicines() { return medicines; }
    public void setMedicines(List<MedicineFrequencyDto> medicines) { this.medicines = medicines; }
}
