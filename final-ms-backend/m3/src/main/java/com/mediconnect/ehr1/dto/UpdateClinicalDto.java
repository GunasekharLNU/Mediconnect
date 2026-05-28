package com.mediconnect.ehr1.dto;

import com.mediconnect.ehr1.Models.PatientStatus;
import com.mediconnect.ehr1.Models.TreatmentOutcome;
import java.util.Map;

public class UpdateClinicalDto {

    private Long patientId;
    private Long doctorId;
    private String clinicalNotes;
    private PatientStatus patientStatus;
    private TreatmentOutcome outcome;
    private Long recordId;
    private Map<String, Object> additionalData;

    // --- Constructors ---

    public UpdateClinicalDto() {
    }

    public UpdateClinicalDto(Long patientId, Long doctorId, String clinicalNotes,
                             PatientStatus patientStatus, TreatmentOutcome outcome,
                             Long recordId, Map<String, Object> additionalData) {
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.clinicalNotes = clinicalNotes;
        this.patientStatus = patientStatus;
        this.outcome = outcome;
        this.recordId = recordId;
        this.additionalData = additionalData;
    }

    // --- Getters and Setters ---

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getClinicalNotes() {
        return clinicalNotes;
    }

    public void setClinicalNotes(String clinicalNotes) {
        this.clinicalNotes = clinicalNotes;
    }

    public PatientStatus getPatientStatus() {
        return patientStatus;
    }

    public void setPatientStatus(PatientStatus patientStatus) {
        this.patientStatus = patientStatus;
    }

    public TreatmentOutcome getOutcome() {
        return outcome;
    }

    public void setOutcome(TreatmentOutcome outcome) {
        this.outcome = outcome;
    }

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public Map<String, Object> getAdditionalData() {
        return additionalData;
    }

    public void setAdditionalData(Map<String, Object> additionalData) {
        this.additionalData = additionalData;
    }
}
