package com.mediconnect.m1.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mediconnect.m1.Models.Patient;
import com.mediconnect.m1.Models.Users;
import com.mediconnect.m1.Repository.PatientRepository;
import com.mediconnect.m1.Repository.UserRepository;
import com.mediconnect.m1.dto.PatientDTO;
import com.mediconnect.m1.dto.PatientResolutionRequest;

import jakarta.transaction.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class ExternalPatientController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientRepository patientRepository;

    // Called by other microservices to check if a user exists
    @GetMapping("/users/{id}/exists")
    public boolean doesUserExist(@PathVariable Long id) {
        return userRepository.existsById(id);
    }

    // Resolve patient: if exists return id else create and return new id
    @PostMapping("/patients/resolve")
    @Transactional
    public Long resolvePatient(@RequestBody PatientResolutionRequest request) {
        Users parentUser = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User " + request.getUserId() + " not found"));

        java.util.Optional<Patient> existing = patientRepository.findByUserAndFullNameAndDob(
                parentUser,
                request.getFullName(),
                request.getDob()
        );

        if (existing.isPresent()) {
            return existing.get().getId();
        }

        Patient newPatient = new Patient();
        newPatient.setFullName(request.getFullName());
        newPatient.setDob(request.getDob());
        newPatient.setGender(request.getGender());
        newPatient.setPhone(request.getPhone());
        newPatient.setBloodGroup(request.getBloodGroup());
    newPatient.setInsurancePolicy(request.getInsurancePolicy());
        newPatient.setUser(parentUser);
        newPatient.setPrimary(false);

        newPatient = patientRepository.save(newPatient);

        return newPatient.getId();
    }

    // Get patient details (used by other services)
    @GetMapping("/patients/{id}")
    public ResponseEntity<PatientDTO> getPatientDetails(@PathVariable Long id) {
        return patientRepository.findById(id)
                .map(patient -> new PatientDTO(
                        patient.getId(),
                        patient.getFullName(),
                        patient.getDob(),
                        patient.getGender(),
                        patient.getUser().getId(),
                        patient.getPhone(),
                        patient.getInsurancePolicy(),
                        patient.getBloodGroup()
                ))
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new RuntimeException("Patient not found"));
    }

    // Get all patients associated with a user
    @GetMapping("/patients/user/{userId}")
    public ResponseEntity<List<PatientDTO>> getPatientsByUserId(@PathVariable Long userId) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<PatientDTO> patients = patientRepository.findByUser(user).stream()
                .map(patient -> new PatientDTO(
                        patient.getId(),
                        patient.getFullName(),
                        patient.getDob(),
                        patient.getGender(),
                        patient.getUser().getId(),
                        patient.getPhone(),
                        patient.getInsurancePolicy(),
                        patient.getBloodGroup()
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(patients);
    }
}
