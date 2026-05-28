package com.mediconnect.M2.Services;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.mediconnect.M2.Models.Doctor;
import com.mediconnect.M2.Repository.DoctorRepository;
import com.mediconnect.M2.dto.DoctorSpecializationResponse;
import com.mediconnect.M2.dto.DoctorSummary;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;

    public DoctorService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    public DoctorSpecializationResponse getSpecializationsWithDoctors() {
        List<String> specializations = doctorRepository.findDistinctSpecializations();

        Map<String, List<DoctorSummary>> doctorsBySpecialization = specializations.stream()
                .collect(Collectors.toMap(
                        spec -> spec,
                        this::mapDoctorsBySpecialization,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));

        return new DoctorSpecializationResponse(specializations, doctorsBySpecialization);
    }

    private List<DoctorSummary> mapDoctorsBySpecialization(String specialization) {
        List<Doctor> doctors = doctorRepository.findBySpecialization(specialization);
        return doctors.stream()
                .map(d -> new DoctorSummary(d.getId(), d.getFullName(), d.getEmail()))
                .toList();
    }
}
