package com.mediconnect.M2.Services;

import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mediconnect.M2.Controllers.PatientClient;
import com.mediconnect.M2.Models.Appointment;
import com.mediconnect.M2.Models.AppointmentMode;
import com.mediconnect.M2.Models.AppointmentStatus;
import com.mediconnect.M2.Models.Doctor;
import com.mediconnect.M2.Repository.AppointmentRepository;
import com.mediconnect.M2.Repository.DoctorRepository;
import com.mediconnect.M2.dto.AppointmentForDoctorResponse;
import com.mediconnect.M2.dto.AppointmentRequest;
import com.mediconnect.M2.dto.AppointmentResponse;
import com.mediconnect.M2.dto.PatientDTO;
import com.mediconnect.M2.exception.AppointmentConflictException;
import com.mediconnect.M2.exception.InvalidAppointmentException;
import com.mediconnect.M2.exception.ResourceNotFoundException;

import feign.FeignException;

@Service
public class AppointmentService {

    private static final Logger log = LoggerFactory.getLogger(AppointmentService.class);

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository; // 2. Add this field
    @Autowired
    private PatientClient patientClient;
    public AppointmentService(AppointmentRepository appointmentRepository,
            DoctorRepository doctorRepository) { // 3. Inject it here
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
    }

    public void bookAppointment(Long userId, Long pid, AppointmentRequest request) {

        // 1. Validate User (Network Call to Module 1)
        if (!patientClient.doesUserExist(userId)) {
            throw new ResourceNotFoundException("User not found via Microservice");
        }

        // 2. Resolve Patient ID (Network Call to Module 1)
        // We send the name/DOB/Policy. Module 1 handles the "Create vs Reuse" logic.
        PatientDTO patientDto = new PatientDTO(
                request.getPatientName(),
                request.getPatientDob(),
                request.getPatientGender(),
        userId, // Link to parent user
        request.getPatientPhone(),
        request.getBloodGroup(),
        request.getInsurancePolicy()
        );


        Long patientId;
        try {
            patientId = patientClient.resolvePatient(patientDto);
        } catch (FeignException feignEx) {
            // If auth-service rejects (e.g., 403), fall back to booking for the current user
            if (feignEx.status() == 403 || feignEx.status() == 401) {
                log.warn("Auth service rejected resolvePatient (status {}). Falling back to userId {} as patientId.", feignEx.status(), userId);
                patientId = pid;
            } else {
                log.error("Failed to resolve patient via auth-service", feignEx);
                throw new InvalidAppointmentException("Unable to resolve patient: " + feignEx.getMessage());
            }
        }

        // 3. Get Doctor (Local DB Call)
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));

        // 4. Check Conflicts (Local DB Call)
        boolean hasConflict = appointmentRepository.existsByDoctorIdAndAppointmentDateAndTimeSlot(
                doctor.getId(), request.getAppointmentDate(), request.getTimeSlot());

        if (hasConflict) throw new AppointmentConflictException("Slot unavailable");

        // 5. Save Appointment (Stores IDs only)
        Appointment appointment = new Appointment();
        appointment.setBookedBy(userId); // Store ID
        appointment.setPatient(patientId);   // Store ID
        appointment.setDoctor(doctor);         // Store Object (Local)
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setTimeSlot(request.getTimeSlot());
        // Set appointment mode (default to IN_PERSON when not provided)
        String modeStr = request.getMode();
        if (modeStr == null || modeStr.isBlank()) {
            appointment.setMode(AppointmentMode.IN_PERSON);
        } else {
            try {
                appointment.setMode(AppointmentMode.valueOf(modeStr));
            } catch (IllegalArgumentException e) {
                throw new InvalidAppointmentException("Invalid appointment mode: '" + modeStr + "'. Allowed: IN_PERSON, VIRTUAL");
            }
        }

        appointmentRepository.save(appointment);
    }

    public List<AppointmentResponse> getAppointmentsByUser(Long userId) {
        // 1. Validate User via Network (Instead of local repo)
        if (!patientClient.doesUserExist(userId)) { // method created in previous step
            throw new ResourceNotFoundException("User " + userId + " not found");
        }

        // 2. Fetch by ID (Refactor Repository to use IDs)
        List<Appointment> appointments = appointmentRepository.findByBookedBy(userId);

        // 3. Map and Fetch Patient Names manually
        return appointments.stream().map(app -> {
            // NETWORK CALL: Fetch Patient Name from Module 1
            PatientDTO patientDto = patientClient.getPatientDetails(app.getPatient());

            // Get doctor information from the appointment's doctor relationship
            Doctor doctor = app.getDoctor();
            
            return new AppointmentResponse(
                    app.getId(),
                    app.getPatient(),
                    patientDto != null ? patientDto.getFullName() : null,
                    app.getAppointmentDate(),
                    app.getTimeSlot(),
                    app.getStatus().name(),
                    doctor != null ? doctor.getId() : null,
                    doctor != null ? doctor.getFullName() : null,
                    doctor != null ? doctor.getSpecialization() : null,
                    app.getMode() != null ? app.getMode().name() : null
            );
        }).toList();
    }


    public List<AppointmentForDoctorResponse> getAppointmentsByDoctor(Long doctorId) {
        System.out.println("Doctor ID requested: " + doctorId);

        if (!doctorRepository.existsById(doctorId)) {
            throw new ResourceNotFoundException("Doctor " + doctorId + " not found");
        }

        List<Appointment> appointments = appointmentRepository.findByDoctorId(doctorId);
        System.out.println("Fetched appointments for doctor " + doctorId);
        System.out.println("Appointments list size: " + appointments.size());

        // Debug: print each appointment object
        for (Appointment app : appointments) {
            System.out.println("[DEBUG] Appointment ID: " + app.getId() +
                    ", PatientID: " + app.getPatient() +
                    ", Date: " + app.getAppointmentDate() +
                    ", TimeSlot: " + app.getTimeSlot() +
                    ", Mode: " + (app.getMode() != null ? app.getMode().name() : "UNKNOWN") +
                    ", Status: " + app.getStatus().name());
        }

        return appointments.stream().map(app -> {
            // NETWORK CALL: Fetch Patient Name from Module 1
            PatientDTO patientDto = patientClient.getPatientDetails(app.getPatient());
            System.out.println("Fetched patient details for PatientID: " + app.getPatient());
            System.out.println("[DEBUG] Patient Full Name: " + patientDto.getFullName());

            return new AppointmentForDoctorResponse(
                    patientDto.getFullName(),
                    app.getAppointmentDate().toString(),
                    app.getTimeSlot(),
                    (app.getMode() != null ? app.getMode().name() : "UNKNOWN"),
                    app.getStatus().name(),
                    app.getId()
            );
        }).toList();
    }


    public void updateStatus(Long appointmentId, String status) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Appointment with ID " + appointmentId + " not found"));

        // Validate status input
        if (!Objects.equals(status, "COMPLETED") && !Objects.equals(status, "CANCELLED")) {
            throw new InvalidAppointmentException(
                    "Invalid appointment status: '" + status + "'. Allowed values are: COMPLETED, CANCELLED");
        }

        if (Objects.equals(status, "COMPLETED")) {
            appointment.setStatus(AppointmentStatus.COMPLETED);
        } else {
            appointment.setStatus(AppointmentStatus.CANCELLED);
        }
        appointmentRepository.save(appointment);
    }
}



