package com.mediconnect.Prescription.Repository;

import com.mediconnect.Prescription.Models.PrescriptionItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrescriptionItemRepository extends JpaRepository<PrescriptionItem, Long> {

    // Custom method to find all items belonging to a specific prescription
    List<PrescriptionItem> findByPrescriptionsId(Long prescriptionId);
}
