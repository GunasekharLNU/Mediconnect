package com.mediconnect.Prescription.Controllers;


import com.mediconnect.Prescription.dto.PatientDTO; // You need to create this DTO next
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

// "name" matches the spring.application.name of Module 1
// "url" points to where Module 1 is running
@FeignClient(name = "auth-service")
public interface PatientClient {

    // Used to fetch the Patient Name for the response JSON
    @GetMapping("/api/patients/{id}")
    PatientDTO getPatient(@PathVariable("id") Long id);

    // Used to fetch all patients associated with a user
    @GetMapping("/api/patients/user/{userId}")
    List<PatientDTO> getPatientsByUserId(@PathVariable("userId") Long userId);
}