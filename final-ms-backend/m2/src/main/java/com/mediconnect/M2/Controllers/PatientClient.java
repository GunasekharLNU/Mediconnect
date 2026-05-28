package com.mediconnect.M2.Controllers;


import com.mediconnect.M2.dto.PatientDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "auth-service") // Point to Module 1
public interface PatientClient {

    // You send the patient details, Module 1 checks if they exist.
    // If yes -> returns existing ID. If no -> creates and returns new ID.
    @PostMapping("/api/patients/resolve")
    Long resolvePatient(@RequestBody PatientDTO patientDetails);

    @GetMapping("/api/users/{id}/exists")
    boolean doesUserExist(@PathVariable("id") Long userId);

    @GetMapping("/api/patients/{id}")
    PatientDTO getPatientDetails(@PathVariable("id") Long id);
}