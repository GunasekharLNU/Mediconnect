package com.mediconnect.Prescription.Controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mediconnect.Prescription.Services.PrescriptionService;
import com.mediconnect.Prescription.dto.MedicineResponse;
import com.mediconnect.Prescription.dto.PatientsResponse;
import com.mediconnect.Prescription.dto.PatientMedicineDto;
import com.mediconnect.Prescription.dto.PrescriptionResponse;
import com.mediconnect.Prescription.dto.SavePrescriptionRequest;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @GetMapping("/patients")
    public ResponseEntity<List<PatientsResponse>> getPatientsForDoctor(@RequestParam Long doctorId) {
        return ResponseEntity.ok(prescriptionService.getPatients(doctorId));
    }

    @GetMapping("/medicines")
    public ResponseEntity<List<MedicineResponse>> AllMedicines(){
        return ResponseEntity.ok(prescriptionService.getMedicines());
    }

    @PostMapping("/add")
    public ResponseEntity<String> Prescriptions(@RequestParam Long doctorId,@RequestBody SavePrescriptionRequest request){
        prescriptionService.setPrescriptions(doctorId, request);
        return ResponseEntity.ok("Prescription Saved Successfully");
    }

    @GetMapping
    public ResponseEntity<List<PrescriptionResponse>> allPrescriptions(@RequestParam Long doctorId){
        return ResponseEntity.ok(prescriptionService.getAllPrescriptions(doctorId));
    }

    @PutMapping
    public ResponseEntity<String> status(@RequestParam Long id, @RequestParam String newStatus){
        prescriptionService.updateStatus(id,newStatus);
        return ResponseEntity.ok("Updated Successfully to : " + newStatus);
    }
    @DeleteMapping
    public ResponseEntity<String> prescription(@RequestParam long id){
        prescriptionService.removePrescription(id);
        return ResponseEntity.ok("Deleted Successfully");
    }

    @GetMapping("/patient-prescriptions")
    public ResponseEntity<List<PatientMedicineDto>> getPatientPrescriptionsByUser(@RequestParam Long userId) {
        return ResponseEntity.ok(prescriptionService.getPatientsWithMedicines(userId));
    }
    
}
