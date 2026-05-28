package com.mediconnect.M2.Controllers;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mediconnect.M2.Models.Appointment;
import com.mediconnect.M2.Repository.AppointmentRepository;
import com.mediconnect.M2.Repository.DoctorRepository;
import com.mediconnect.M2.Services.AppointmentService;
import com.mediconnect.M2.dto.AppointmentRequest;
import com.mediconnect.M2.dto.AppointmentResponse;
import com.mediconnect.M2.dto.DoctorDTO;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping("/book")
    public ResponseEntity<?> bookAppointment(
            @RequestParam Long userId,
            @RequestParam Long patientUserID,
            @RequestBody AppointmentRequest request) {

        appointmentService.bookAppointment(userId,patientUserID,request);
        return ResponseEntity.ok("Appointment booked successfully");
    }

    @GetMapping
    public ResponseEntity<?> Appointments(@RequestParam Long userId){
        return ResponseEntity.ok(appointmentService.getAppointmentsByUser(userId));

    }

    @PostMapping("/doctors")
    @Transactional
    public ResponseEntity<?> createDoctor(@RequestBody DoctorDTO doctorDTO) {
        if (doctorDTO.getId() == null) {
            return ResponseEntity.badRequest().body("Doctor ID is required");
        }

        if (doctorRepository.existsById(doctorDTO.getId())) {
            return ResponseEntity.status(409).body("Doctor already exists with id " + doctorDTO.getId());
        }

        try {
            doctorRepository.insertDoctor(
                    doctorDTO.getId(),
                    doctorDTO.getFullName(),
                    doctorDTO.getSpecialization(),
                    doctorDTO.getEmail()
            );
        } catch (DataIntegrityViolationException ex) {
            return ResponseEntity.internalServerError().body("Failed to create doctor: " + ex.getMostSpecificCause().getMessage());
        }

        DoctorDTO response = new DoctorDTO(
                doctorDTO.getId(),
                doctorDTO.getFullName(),
                doctorDTO.getSpecialization(),
                doctorDTO.getEmail()
        );
        return ResponseEntity.ok(response);
    }
    @GetMapping("/doctor-appointments")
    public ResponseEntity<?> AppointmentsForDoctor(@RequestParam long doctorId){
        return ResponseEntity.ok(appointmentService.getAppointmentsByDoctor(doctorId));
    }

    @PutMapping("/update-status")
    public ResponseEntity<?> status(@RequestParam long appointmentId,@RequestParam String status){
        appointmentService.updateStatus(appointmentId,status);
        return ResponseEntity.ok("Status Updated Successfully");
    }
    @GetMapping("/doctor/{doctorId}/patient-ids")
    public ResponseEntity<List<Long>> getPatientIdsByDoctor(@PathVariable Long doctorId) {
        List<Long> patientIds = appointmentRepository.findDistinctPatientIdsByDoctorId(doctorId);
        return ResponseEntity.ok(patientIds);
    }


    @GetMapping("/doctors/{id}")
    public ResponseEntity<DoctorDTO> getDoctorById(@PathVariable Long id) {
        return doctorRepository.findById(id)
                .map(doctor -> new DoctorDTO(
                        doctor.getId(),
                        doctor.getFullName(),
                        doctor.getSpecialization(),
                        doctor.getEmail()
                ))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // In Module 2: AppointmentController.java

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponse> getAppointment(@PathVariable Long id) {
        return appointmentRepository.findById(id)
                .map(this::convertToDto) // You need a helper to convert Entity -> DTO
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<AppointmentResponse>> getAppointmentsByDoctor(@PathVariable Long doctorId) {
        List<Appointment> appointments = appointmentRepository.findByDoctorId(doctorId);
        List<AppointmentResponse> dtos = appointments.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    // Helper method in Controller or Service
    private AppointmentResponse convertToDto(Appointment app) {
    return new AppointmentResponse(
        app.getId(),
        app.getPatient(),
        null, // patient name can be resolved in M4 via Patient service
        app.getAppointmentDate(),
        app.getTimeSlot(),
        app.getStatus().name(),
        app.getDoctor() != null ? app.getDoctor().getId() : null,
        app.getMode() != null ? app.getMode().name() : null
    );
    }
}

