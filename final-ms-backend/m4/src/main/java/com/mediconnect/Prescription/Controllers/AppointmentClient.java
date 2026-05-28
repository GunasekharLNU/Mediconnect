package com.mediconnect.Prescription.Controllers;


import com.mediconnect.Prescription.dto.AppointmentDTO; // Ensure this matches your DTO package
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

// "name" matches the spring.application.name of Module 2
// "url" points to where Module 2 is running
@FeignClient(name = "appointment-service")
public interface AppointmentClient {

    // Used by setPrescriptions() to validate the appointment exists
    // and by getAllPrescriptions() to get the date
    @GetMapping("/api/appointments/{id}")
    AppointmentDTO getAppointment(@PathVariable("id") Long id);

    // Used by getPatients() to find all patients a doctor has seen
    @GetMapping("/api/appointments/doctor/{doctorId}")
    List<AppointmentDTO> getAppointmentsByDoctor(@PathVariable("doctorId") Long doctorId);
}