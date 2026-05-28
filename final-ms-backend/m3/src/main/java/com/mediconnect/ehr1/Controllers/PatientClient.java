package com.mediconnect.ehr1.Controllers;


import com.mediconnect.ehr1.dto.PatientDTO;  // You need to copy/create this DTO in M3
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "auth-service") // Ensure URL matches Module 1
public interface PatientClient {

    @GetMapping("/api/patients/{id}")
    PatientDTO getPatientById(@PathVariable("id") Long id);
}







