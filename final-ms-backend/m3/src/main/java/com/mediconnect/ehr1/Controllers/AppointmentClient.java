package com.mediconnect.ehr1.Controllers;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "appointment-service")
public interface AppointmentClient {
    // You need an endpoint in Module 2 that returns just the Patient IDs for a doctor
    @GetMapping("/api/appointments/doctor/{doctorId}/patient-ids")
    List<Long> getPatientIdsByDoctor(@PathVariable("doctorId") Long doctorId);
}