package com.mediconnect.M2.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mediconnect.M2.Models.Doctor;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    @Query("SELECT DISTINCT d.specialization FROM Doctor d")
    List<String> findDistinctSpecializations();

    List<Doctor> findBySpecialization(String specialization);

    Optional<Doctor> findByEmail(String email);

    @Modifying
    @Query(value = "INSERT INTO doctors (id, full_name, specialization, email) VALUES (:id, :fullName, :specialization, :email)", nativeQuery = true)
    void insertDoctor(@Param("id") Long id,
                      @Param("fullName") String fullName,
                      @Param("specialization") String specialization,
                      @Param("email") String email);
}