package com.mediconnect.m1.Repository;


import com.mediconnect.m1.Models.Patient;
import com.mediconnect.m1.Models.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    Optional<Patient> findByUserAndIsPrimaryTrue(Users user);
    Optional<Patient> findByUserAndFullNameAndDob(Users user, String fullName, LocalDate dob);

    List<Patient> findByUser(Users user);
}
