package com.mediconnect.Prescription.Repository;

import com.mediconnect.Prescription.Models.Prescriptions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PrescriptionsRepository extends JpaRepository<Prescriptions, Long> {

    // Find all prescriptions for a specific patient
    List<Prescriptions> findByPatient(Long patientId);

    // Find the specific prescription for a given appointment
//    List<Prescriptions> findByAppointmentId(Long appointmentId);

    // Find all prescriptions written by a specific doctor
    List<Prescriptions> findByDoctor(Long doctorId);

    boolean existsByAppointment(Long appointmentId);

    Optional<Prescriptions> findByAppointment(Long appointmentId);
}
