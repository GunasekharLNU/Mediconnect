package com.mediconnect.M2.Controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mediconnect.M2.Repository.DoctorRepository;
import com.mediconnect.M2.Services.DoctorService;
import com.mediconnect.M2.dto.DoctorDTO;
import com.mediconnect.M2.dto.DoctorSpecializationResponse;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/doctor")
public class DoctorController {

    private final DoctorService doctorService;
    private final DoctorRepository doctorRepository;

    public DoctorController(DoctorService doctorService, DoctorRepository doctorRepository) {
        this.doctorService = doctorService;
        this.doctorRepository = doctorRepository;
    }

    @GetMapping("/specialization")
    public ResponseEntity<DoctorSpecializationResponse> getSpecializationsWithDoctors() {
        return ResponseEntity.ok(doctorService.getSpecializationsWithDoctors());
    }

    @GetMapping("/by-email")
    public ResponseEntity<DoctorDTO> getDoctorByEmail(@RequestParam String email) {
        return doctorRepository.findByEmail(email)
                .map(doctor -> new DoctorDTO(
                        doctor.getId(),
                        doctor.getFullName(),
                        doctor.getSpecialization(),
                        doctor.getEmail()
                ))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
