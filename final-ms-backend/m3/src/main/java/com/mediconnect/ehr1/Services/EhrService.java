package com.mediconnect.ehr1.Services;

import com.mediconnect.ehr1.Controllers.AppointmentClient;
import com.mediconnect.ehr1.Controllers.DoctorClient;
import com.mediconnect.ehr1.Controllers.PatientClient;
import com.mediconnect.ehr1.Models.EhrRecord;
import com.mediconnect.ehr1.Models.EhrRecordType;
import com.mediconnect.ehr1.Models.JsonDetails.AuditDetails;
import com.mediconnect.ehr1.Models.JsonDetails.DiagnosisDetails;
import com.mediconnect.ehr1.Models.JsonDetails.LabResultDetails;
import com.mediconnect.ehr1.Models.TreatmentOutcome;
import com.mediconnect.ehr1.Repository.EhrRecordRepository;
import com.mediconnect.ehr1.dto.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class EhrService {

    @Autowired
    private AppointmentClient appointmentClient;

    @Autowired
    private EhrRecordRepository ehrRecordRepository;

    @Autowired
    private DoctorClient doctorClient;

    @Autowired
    private PatientClient patientClient;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    // ==================================================================================
    // 1. DASHBOARD
    // ==================================================================================
    public List<PatientSummaryDto> getDoctorDashboard(Long doctorId) {

        // 1. CALL MODULE 2: Get list of Patient IDs
        List<Long> patientIds = appointmentClient.getPatientIdsByDoctor(doctorId);

        // 2. Process each ID
        return patientIds.stream()
                .distinct() // Ensure no duplicates
                .map(patientId -> {
                    // 3. CALL MODULE 1: Get Patient Details
                    PatientDTO patientDetails = patientClient.getPatientById(patientId);

                    // 4. Combine data into DTO
                    return convertToDto(patientId, patientDetails);
                })
                .collect(Collectors.toList());
    }

    private PatientSummaryDto convertToDto(Long patientId, PatientDTO patientDetails) {
        PatientSummaryDto dto = new PatientSummaryDto();

        // Data from Module 1 (Patient Service)
        dto.setPatientId(patientId);
        dto.setFullName(patientDetails.getFullName());
        dto.setGender(patientDetails.getGender()); // Ensure Gender is Enum or String match
        dto.setDateOfBirth(patientDetails.getDob());
        dto.setBloodType(patientDetails.getBloodGroup()); // Set blood type from patient details

        // Data from Module 3 (EHR Database)
        Optional<EhrRecord> latestRecord = ehrRecordRepository
                .findFirstByPatientOrderByCreatedAtDesc(patientId);

        if (latestRecord.isPresent() && latestRecord.get().getPatientStatus() != null) {
            dto.setStatus(latestRecord.get().getPatientStatus().name());
            dto.setClinicalLastUpdated(latestRecord.get().getCreatedAt().toLocalDate());
            
            // Set outcome if available
            if (latestRecord.get().getOutcome() != null) {
                dto.setOutcome(latestRecord.get().getOutcome().name());
            } else {
                dto.setOutcome("ON_TREATMENT"); // Default outcome
            }
        } else {
            dto.setStatus("ACTIVE");
            dto.setOutcome("ON_TREATMENT"); // Default outcome
            dto.setClinicalLastUpdated(LocalDate.now());
        }

        // Logic for Primary Diagnosis
        Optional<EhrRecord> latestDiagnosisOpt = ehrRecordRepository
                .findFirstByPatientAndEhrRecordTypeOrderByCreatedAtDesc(patientId, EhrRecordType.DIAGNOSIS);

        if (latestDiagnosisOpt.isPresent()) {
            EhrRecord record = latestDiagnosisOpt.get();
            DiagnosisDetails details = parseJson(record.getDescription(), DiagnosisDetails.class);
            dto.setPrimaryDiagnosis(details != null ? details.getDiagnosisName() : "Error Parsing Diagnosis");
        } else {
            dto.setPrimaryDiagnosis("No Diagnosis");
        }

        return dto;
    }

    // ==================================================================================
    // 2. STATUS UPDATES
    // ==================================================================================
    public void updateStatus(UpdateStatusDto request) {
        // Validate Patient (Network Call)
        PatientDTO patient = patientClient.getPatientById(request.getPatientId());
        if (patient == null) throw new RuntimeException("Patient not found");

        // Validate Doctor (Network Call)
        DoctorDTO doctor = doctorClient.getDoctorById(request.getDoctorId());
        if (doctor == null) throw new RuntimeException("Doctor not found");

        EhrRecord record = new EhrRecord();
        record.setPatient(request.getPatientId()); // ID ONLY
        record.setDoctor(request.getDoctorId());   // ID ONLY
        record.setEhrRecordType(EhrRecordType.AUDIT);
        record.setPatientStatus(request.getPatientStatus());

        try {
            AuditDetails details = new AuditDetails();
            details.setAction("STATUS_UPDATE");
            details.setPerformedBy(doctor.getFullName());
            details.setEntity("PATIENT");
            details.setSource("EHR_DASHBOARD");
            details.setDetails("Patient status changed to " + request.getPatientStatus());
            record.setDescription(objectMapper.writeValueAsString(details));
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate JSON for status update", e);
        }

        ehrRecordRepository.save(record);
    }

    // ==================================================================================
    // 2b. COMBINED STATUS / OUTCOME UPDATE
    // ==================================================================================
    public void updateClinical(UpdateClinicalDto request) {
        if (request.getPatientId() == null || request.getDoctorId() == null) {
            throw new RuntimeException("patientId and doctorId are required");
        }

        // Validate Patient
        PatientDTO patient = patientClient.getPatientById(request.getPatientId());
        if (patient == null) throw new RuntimeException("Patient not found");

        // Validate Doctor
        DoctorDTO doctor = doctorClient.getDoctorById(request.getDoctorId());
        if (doctor == null) throw new RuntimeException("Doctor not found");

        // Update status (adds AUDIT record) if provided
        if (request.getPatientStatus() != null) {
            EhrRecord statusRecord = new EhrRecord();
            statusRecord.setPatient(request.getPatientId());
            statusRecord.setDoctor(request.getDoctorId());
            statusRecord.setEhrRecordType(EhrRecordType.AUDIT);
            statusRecord.setPatientStatus(request.getPatientStatus());

            try {
                AuditDetails details = new AuditDetails();
                details.setAction("STATUS_UPDATE");
                details.setPerformedBy(doctor.getFullName());
                details.setEntity("PATIENT");
                details.setSource("EHR_DASHBOARD");
                details.setDetails("Patient status changed to " + request.getPatientStatus());
                statusRecord.setDescription(objectMapper.writeValueAsString(details));
            } catch (Exception e) {
                throw new RuntimeException("Failed to generate JSON for status update", e);
            }

            ehrRecordRepository.save(statusRecord);
        }

        // Update outcome on a record if provided
        if (request.getOutcome() != null) {
            EhrRecord target;
            if (request.getRecordId() != null) {
                target = ehrRecordRepository.findById(request.getRecordId())
                        .orElseThrow(() -> new RuntimeException("Record not found: " + request.getRecordId()));
                if (!target.getPatient().equals(request.getPatientId())) {
                    throw new RuntimeException("Mismatch: Record does not belong to this patient");
                }
            } else {
                target = ehrRecordRepository.findFirstByPatientOrderByCreatedAtDesc(request.getPatientId())
                        .orElseThrow(() -> new RuntimeException("No records found for patient to update outcome"));
            }

            target.setOutcome(request.getOutcome());
            ehrRecordRepository.save(target);
        }
    }

    // ==================================================================================
    // 3. GET PATIENT HISTORY
    // ==================================================================================
    public PatientEhrDataDto getPatientEhr(Long patientId) {
        // Network Call
        PatientDTO patient = patientClient.getPatientById(patientId);
        if (patient == null) throw new RuntimeException("Patient not found");

        List<EhrRecord> allRecords = ehrRecordRepository.findByPatientOrderByCreatedAtDesc(patientId);

        PatientEhrDataDto dto = new PatientEhrDataDto();
        dto.setPatientId(patientId);
        dto.setFullName(patient.getFullName());
        dto.setGender(patient.getGender());
        dto.setDob(patient.getDob());
        dto.setBloodGroup(patient.getBloodGroup());

        // Map Diagnoses
        dto.setDiagnoses(allRecords.stream()
                .filter(r -> r.getEhrRecordType() == EhrRecordType.DIAGNOSIS)
                .map(r -> parseJson(r.getDescription(), DiagnosisDetails.class))
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList()));

        // Map Lab Results
        dto.setLabResults(allRecords.stream()
                .filter(r -> r.getEhrRecordType() == EhrRecordType.LAB_RESULT)
                .map(r -> parseJson(r.getDescription(), LabResultDetails.class))
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList()));

        // Map Audit History
        dto.setAuditHistory(allRecords.stream()
                .filter(r -> r.getEhrRecordType() == EhrRecordType.AUDIT)
                .map(r -> {
                    AuditDetails details = parseJson(r.getDescription(), AuditDetails.class);
                    if (details == null) return null;
                    ActivityLogDto log = new ActivityLogDto();
                    log.setUser(details.getPerformedBy());
                    log.setAction(details.getAction());
                    log.setLogEntry(details.getDetails());
                    log.setTime(r.getCreatedAt());
                    return log;
                })
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList()));

        return dto;
    }

    // ==================================================================================
    // 4. UPDATE RECORD (CREATE/EDIT)
    // ==================================================================================
    public void updateRecord(EhrUpdateDto request) {
        EhrRecord record;
        boolean isUpdate = (request.getRecordId() != null);

        if (isUpdate) {
            // CASE 1: UPDATE EXISTING
            record = ehrRecordRepository.findById(request.getRecordId())
                    .orElseThrow(() -> new RuntimeException("Record not found: " + request.getRecordId()));

            if (!record.getPatient().equals(request.getPatientId())) {
                throw new RuntimeException("Mismatch: Record does not belong to this patient");
            }
        } else {
            // CASE 2: CREATE NEW
            record = new EhrRecord();
            record.setPatient(request.getPatientId()); // ID ONLY
            record.setCreatedAt(LocalDateTime.now());

            // Safe Inheritance of Status
            Optional<EhrRecord> previousRecord = ehrRecordRepository.findFirstByPatientOrderByCreatedAtDesc(request.getPatientId());
            if (previousRecord.isPresent() && previousRecord.get().getPatientStatus() != null) {
                record.setPatientStatus(previousRecord.get().getPatientStatus());
            } else {
                record.setPatientStatus(com.mediconnect.ehr1.Models.PatientStatus.ACTIVE);
            }
        }

        // Validate Doctor (Network Call)
        DoctorDTO doctor = doctorClient.getDoctorById(request.getDoctorId());
        if (doctor == null) throw new RuntimeException("Doctor not found");

        record.setDoctor(request.getDoctorId()); // ID ONLY
        record.setEhrRecordType(request.getRecordType());

        try {
            record.setDescription(objectMapper.writeValueAsString(request.getData()));
            ehrRecordRepository.save(record);

            String action = isUpdate ? "UPDATE" : "CREATE";
            createSmartAuditLog(record, request.getData(), doctor, action);

        } catch (Exception e) {
            throw new RuntimeException("Error processing record data", e);
        }
    }

    // ==================================================================================
    // 5. HELPER METHODS
    // ==================================================================================

    private void createSmartAuditLog(EhrRecord sourceRecord, Map<String, Object> data, DoctorDTO doctor, String actionType) {
        try {
            EhrRecord audit = new EhrRecord();
            audit.setPatient(sourceRecord.getPatient());
            audit.setDoctor(doctor.getId());
            audit.setEhrRecordType(EhrRecordType.AUDIT);
            audit.setCreatedAt(LocalDateTime.now());

            AuditDetails details = new AuditDetails();
            details.setAction(actionType);
            details.setPerformedBy(doctor.getFullName()); // Use DTO name
            details.setSource("EHR_EDITOR");
            details.setEntity(sourceRecord.getEhrRecordType().name());

            String summary = "Record Modified";
            if (sourceRecord.getEhrRecordType() == EhrRecordType.DIAGNOSIS) {
                summary = actionType + " Dx: " + data.getOrDefault("diagnosisName", "Unknown");
            } else if (sourceRecord.getEhrRecordType() == EhrRecordType.LAB_RESULT) {
                summary = actionType + " Lab: " + data.getOrDefault("testName", "Unknown");
            }

            details.setDetails(summary);
            audit.setDescription(objectMapper.writeValueAsString(details));

            ehrRecordRepository.save(audit);

        } catch (Exception e) {
            System.err.println("Failed to save audit log: " + e.getMessage());
        }
    }

    private <T> T parseJson(String json, Class<T> clazz) {
        try {
            if (json == null || json.isEmpty()) return null;
            return objectMapper.readValue(json, clazz);
        } catch (Exception e) {
            System.err.println("JSON Error: " + e.getMessage());
            return null;
        }
    }
}