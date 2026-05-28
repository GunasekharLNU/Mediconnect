package com.mediconnect.Prescription.Repository;


import com.mediconnect.Prescription.Models.Medicines;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MedicinesRepository extends JpaRepository<Medicines, Long> {
    Optional<Medicines> findByMedicineNameIgnoreCase(String medicineName);
}