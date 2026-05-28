// package com.mediconnect.Prescription.Services;

// import com.mediconnect.Prescription.Controllers.AppointmentClient;
// import com.mediconnect.Prescription.Controllers.PatientClient;
// import com.mediconnect.Prescription.Models.Medicines;
// import com.mediconnect.Prescription.Models.PrescriptionItem;
// import com.mediconnect.Prescription.Models.Prescriptions;
// import com.mediconnect.Prescription.Repository.MedicinesRepository;
// import com.mediconnect.Prescription.Repository.PrescriptionsRepository;
// import com.mediconnect.Prescription.Repository.TreatmentStatus;
// import com.mediconnect.Prescription.dto.*; // Ensure AppointmentDTO and PatientDTO are here
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.stereotype.Service;
// import org.springframework.transaction.annotation.Transactional;

// import java.util.List;
// import java.util.stream.Collectors;

// @Service
// public class PrescriptionService {

//     private final PrescriptionsRepository prescriptionsRepository;
//     private final MedicinesRepository medicinesRepository;

//     // MICROSERVICES CHANGE: Inject Clients instead of Repositories
//     @Autowired private AppointmentClient appointmentClient;
//     @Autowired private PatientClient patientClient;

//     public PrescriptionService(PrescriptionsRepository prescriptionsRepository,
//                                MedicinesRepository medicinesRepository) {
//         this.prescriptionsRepository = prescriptionsRepository;
//         this.medicinesRepository = medicinesRepository;
//     }

//     // 1. GET PATIENTS (Via Appointment Microservice)
//     public List<PatientsResponse> getPatients(Long doctorId) {
//         // NETWORK CALL: Fetch list of appointments from Module 2
//         List<AppointmentDTO> appointments = appointmentClient.getAppointmentsByDoctor(doctorId);

//         return appointments.stream()
//                 .filter(app -> !"CANCELLED".equals(app.getStatus()))
//                 .map(app -> {
//                     boolean exists = prescriptionsRepository.existsByAppointment(app.getId());
//                     return new PatientsResponse(
//                             app.getId(),
//                             app.getPatientId(),    // ID from DTO
//                             app.getPatientName(),  // Name from DTO (if null, fetch below)
//                             exists
//                     );
//                 })
//                 .collect(Collectors.toList());
//     }

//     public List<MedicineResponse> getMedicines() {
//         return medicinesRepository.findAll().stream()
//                 .map(med -> new MedicineResponse(med.getId(), med.getMedicineName()))
//                 .toList();
//     }

//     // 2. SET PRESCRIPTION (Store IDs only)
//     @Transactional
//     public void setPrescriptions(Long doctorId, SavePrescriptionRequest request) {
//         // VALIDATE APPOINTMENT (Network Call)
//         // We use the client to ensure the appointment actually exists before saving
//         AppointmentDTO appointment = appointmentClient.getAppointment(request.getAppointmentId());

//         if (appointment == null) {
//             throw new RuntimeException("Appointment doesn't exist");
//         }

//         // Find existing or create new
//         Prescriptions prescription = prescriptionsRepository.findByAppointment(request.getAppointmentId())
//                 .orElse(new Prescriptions());

//         // Set IDs (No Entities!)
//         if (prescription.getId() == null) {
//             prescription.setAppointment(request.getAppointmentId()); // Store ID
//             prescription.setPatient(appointment.getPatientId());     // Store ID
//             prescription.setDoctor(doctorId);                        // Store ID
//             prescription.setTreatmentStatus(TreatmentStatus.ACTIVE);
//         } else {
//             prescription.getItems().clear();
//         }

//         prescription.setRemarks(request.getRemarks());

//         // Add Medicines (Local Entity - this is fine)
//         for (SavePrescriptionRequest.PrescriptionItemRequest itemReq : request.getItems()) {
//             Medicines medicine = medicinesRepository.findById(itemReq.getMedicineId())
//                     .orElseThrow(() -> new RuntimeException("Medicine not Found: " + itemReq.getMedicineId()));

//             PrescriptionItem item = new PrescriptionItem();
//             item.setMedicine(medicine);
//             item.setFrequency(itemReq.getFrequency());

//             // Use the helper method in your entity
//             prescription.addItem(item);
//         }

//         prescriptionsRepository.save(prescription);
//     }

//     // 3. GET ALL (Fetch Names via Network)
//     public List<PrescriptionResponse> getAllPrescriptions(Long doctorId){
//         List<Prescriptions> prescriptions = prescriptionsRepository.findByDoctor(doctorId);

//         return prescriptions.stream().map(prescription -> {

//             // NETWORK CALL: Get Patient Name (We only have ID in DB)
//             PatientDTO patient = patientClient.getPatient(prescription.getPatient());
//             String patientName = (patient != null) ? patient.getFullName() : "Unknown";

//             // NETWORK CALL: Get Date (We only have ID in DB)
//             AppointmentDTO appointment = appointmentClient.getAppointment(prescription.getAppointment());
//             String dateStr = (appointment != null) ? appointment.getDate().toString() : "Unknown";

//             List<PrescriptionResponse.PrescriptionItemDetail> itemDtos = prescription.getItems().stream()
//                     .map(item -> new PrescriptionResponse.PrescriptionItemDetail(
//                             item.getMedicine().getMedicineName(),
//                             item.getFrequency()
//                     )).collect(Collectors.toList());

//             return new PrescriptionResponse(
//                     prescription.getId(),
//                     patientName, // From Network
//                     prescription.getTreatmentStatus().name(),
//                     dateStr,     // From Network
//                     prescription.getRemarks(),
//                     itemDtos
//             );
//         }).collect(Collectors.toList());
//     }

//     // Methods that rely purely on local IDs (updateStatus, removePrescription)
//     // usually don't need changes unless they returned Entities before.
//     public void updateStatus(Long id, String status) {
//         Prescriptions prescription = prescriptionsRepository.findById(id)
//                 .orElseThrow(() -> new RuntimeException("Prescription not found"));

//         if ("COMPLETED".equals(status)) {
//             prescription.setTreatmentStatus(TreatmentStatus.COMPLETED);
//         } else {
//             prescription.setTreatmentStatus(TreatmentStatus.ACTIVE);
//         }
//         prescriptionsRepository.save(prescription);
//     }

//     public void removePrescription(Long id){
//         if (prescriptionsRepository.existsById(id)){
//             prescriptionsRepository.deleteById(id);
//         } else {
//             throw new RuntimeException("Prescription not found");
//         }
//     }
// }



 
package com.mediconnect.Prescription.Services;
 
import com.mediconnect.Prescription.Controllers.AppointmentClient;
import com.mediconnect.Prescription.Controllers.PatientClient;
import com.mediconnect.Prescription.Models.Medicines;
import com.mediconnect.Prescription.Models.PrescriptionItem;
import com.mediconnect.Prescription.Models.Prescriptions;
import com.mediconnect.Prescription.Repository.MedicinesRepository;
import com.mediconnect.Prescription.Repository.PrescriptionsRepository;
import com.mediconnect.Prescription.Repository.TreatmentStatus;
import com.mediconnect.Prescription.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
 
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
 
@Service
public class PrescriptionService {
 
    private final PrescriptionsRepository prescriptionsRepository;
    private final MedicinesRepository medicinesRepository;
 
    @Autowired private AppointmentClient appointmentClient;
    @Autowired private PatientClient patientClient;
 
    public PrescriptionService(PrescriptionsRepository prescriptionsRepository,
                               MedicinesRepository medicinesRepository) {
        this.prescriptionsRepository = prescriptionsRepository;
        this.medicinesRepository = medicinesRepository;
    }
 
    // 1. GET PATIENTS (Deduplicated by patientId - Unique patients only)
    public List<PatientsResponse> getPatients(Long doctorId) {
        List<AppointmentDTO> appointments;
        try {
            appointments = appointmentClient.getAppointmentsByDoctor(doctorId);
        } catch (Exception e) {
            appointments = null; // Trigger fallback if service is down
        }
 
        if (appointments != null && !appointments.isEmpty()) {
            // Use LinkedHashMap to preserve insertion order and deduplicate by patientId
            Map<Long, PatientsResponse> uniquePatients = new LinkedHashMap<>();
            
            appointments.stream()
                    .filter(app -> app != null && app.getId() != null && app.getPatientId() != null)
                    .filter(app -> !"CANCELLED".equals(app.getStatus()))
                    .forEach(app -> {
                        // Only add this patient if not already present (keep first occurrence)
                        uniquePatients.putIfAbsent(app.getPatientId(), new PatientsResponse(
                                app.getId(),
                                app.getPatientId(),
                                getPatientNameWithFallback(app.getPatientId(), app.getPatientName()),
                                prescriptionsRepository.existsByAppointment(app.getId())
                        ));
                    });
            
            return new ArrayList<>(uniquePatients.values());
        }
 
        // --- FALLBACK LOGIC: When Appointment Service is empty or down ---
        List<Prescriptions> prescriptions = prescriptionsRepository.findByDoctor(doctorId);
        if (prescriptions == null || prescriptions.isEmpty()) return List.of();
 
        // Also deduplicate fallback results by patientId
        Map<Long, PatientsResponse> uniquePatients = new LinkedHashMap<>();
        prescriptions.forEach(p -> {
            uniquePatients.putIfAbsent(p.getPatient(), new PatientsResponse(
                    p.getAppointment(),
                    p.getPatient(),
                    getPatientNameWithFallback(p.getPatient(), null),
                    true
            ));
        });
        
        return new ArrayList<>(uniquePatients.values());
    }
 
    // Helper to dry up Patient Name fetching
    private String getPatientNameWithFallback(Long patientId, String defaultName) {
        if (defaultName != null && !defaultName.isEmpty()) return defaultName;
        if (patientId == null) return "Unknown";
        try {
            PatientDTO p = patientClient.getPatient(patientId);
            return (p != null && p.getFullName() != null) ? p.getFullName() : "Unknown";
        } catch (Exception e) {
            return "Unknown";
        }
    }
 
    @Transactional
    public void setPrescriptions(Long doctorId, SavePrescriptionRequest request) {
        // VALIDATE APPOINTMENT
        AppointmentDTO appointment = appointmentClient.getAppointment(request.getAppointmentId());
        if (appointment == null) {
            throw new RuntimeException("Appointment doesn't exist");
        }
 
        Prescriptions prescription = prescriptionsRepository.findByAppointment(request.getAppointmentId())
                .orElse(new Prescriptions());
 
        if (prescription.getId() == null) {
            prescription.setAppointment(request.getAppointmentId());
            Long patientId = (request.getPatientId() != null) ? request.getPatientId() : appointment.getPatientId();
            if (patientId == null) {
                throw new RuntimeException("Patient id missing");
            }
            prescription.setPatient(patientId);
            prescription.setDoctor(doctorId);
            prescription.setTreatmentStatus(TreatmentStatus.ACTIVE);
        } else {
            prescription.getItems().clear();
        }
 
        prescription.setRemarks(request.getRemarks());
 
        for (SavePrescriptionRequest.PrescriptionItemRequest itemReq : request.getItems()) {
            Medicines medicine = medicinesRepository.findById(itemReq.getMedicineId())
                    .orElseThrow(() -> new RuntimeException("Medicine not Found: " + itemReq.getMedicineId()));
 
            PrescriptionItem item = new PrescriptionItem();
            item.setMedicine(medicine);
            item.setFrequency(itemReq.getFrequency());
            prescription.addItem(item);
        }
 
        prescriptionsRepository.save(prescription);
    }
 
    public List<PrescriptionResponse> getAllPrescriptions(Long doctorId){
        List<Prescriptions> prescriptions = prescriptionsRepository.findByDoctor(doctorId);
 
        return prescriptions.stream().map(prescription -> {
            PatientDTO patient = null;
            try { patient = patientClient.getPatient(prescription.getPatient()); } catch (Exception ignored) {}
            String patientName = (patient != null) ? patient.getFullName() : "Unknown";
 
            AppointmentDTO appointment = null;
            try { appointment = appointmentClient.getAppointment(prescription.getAppointment()); } catch (Exception ignored) {}
            String dateStr = (appointment != null && appointment.getDate() != null) ? appointment.getDate().toString() : "Unknown";
 
            List<PrescriptionResponse.PrescriptionItemDetail> itemDtos = prescription.getItems().stream()
                    .map(item -> new PrescriptionResponse.PrescriptionItemDetail(
                            item.getMedicine().getMedicineName(),
                            item.getFrequency()
                    )).collect(Collectors.toList());
 
            return new PrescriptionResponse(
                    prescription.getId(),
                    patientName,
                    prescription.getTreatmentStatus().name(),
                    dateStr,
                    prescription.getRemarks(),
                    itemDtos
            );
        }).collect(Collectors.toList());
    }
 
    public List<MedicineResponse> getMedicines() {
        return medicinesRepository.findAll().stream()
                .map(med -> new MedicineResponse(med.getId(), med.getMedicineName()))
                .toList();
    }

    public List<PatientMedicineDto> getPatientsWithMedicines(Long userId) {
        // 1. Get all patients for this user from M1
        List<PatientDTO> patients = patientClient.getPatientsByUserId(userId);

        System.out.println(patients);
        
        if (patients == null || patients.isEmpty()) {
            return List.of();
        }
        
        // 2. For each patient, get their prescription and medicines
        return patients.stream()
                .map(patient -> {
                    // Get prescription for this patient (only one per patient)
                    List<Prescriptions> prescriptions = prescriptionsRepository.findByPatient(patient.getId());
                    System.out.println("Patient: " + patient.getFullName() + ", Patient id: " + patient.getId() + ", Prescriptions found: " + (prescriptions != null ? prescriptions.size() : "null"));
                    if (prescriptions == null || prescriptions.isEmpty()) {
                        // No prescription for this patient
                        return new PatientMedicineDto(
                                patient.getFullName(),
                                "no prescription found",
                                List.of()
                        );
                    }
                    
                    // Get the first (and only) prescription
                    Prescriptions prescription = prescriptions.get(0);
                    
                    // Extract all medicines from prescription_items with their frequencies
                    List<MedicineFrequencyDto> medicines = prescription.getItems().stream()
                            .map(item -> new MedicineFrequencyDto(
                                    item.getMedicine().getMedicineName(),
                                    item.getFrequency()
                            ))
                            .collect(Collectors.toList());
                    
                    // Build DTO with patient name, remarks from prescription, and medicines
                    return new PatientMedicineDto(
                            patient.getFullName(),
                            prescription.getRemarks(),
                            medicines
                    );
                })
                .collect(Collectors.toList());
    }
 
    public void updateStatus(Long id, String status) {
        Prescriptions prescription = prescriptionsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Prescription not found"));
        prescription.setTreatmentStatus("COMPLETED".equals(status) ? TreatmentStatus.COMPLETED : TreatmentStatus.ACTIVE);
        prescriptionsRepository.save(prescription);
    }
 
    public void removePrescription(Long id){
        if (prescriptionsRepository.existsById(id)){
            prescriptionsRepository.deleteById(id);
        } else {
            throw new RuntimeException("Prescription not found");
        }
    }
}
 