package com.mediconnect.ehr1.Controllers;


import com.mediconnect.ehr1.dto.DoctorDTO; // You need to create this DTO
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "appointment-service") // Point to Module 2
public interface DoctorClient {

    @GetMapping("/api/appointments/doctors/{id}")
    DoctorDTO getDoctorById(@PathVariable("id") Long id);
}