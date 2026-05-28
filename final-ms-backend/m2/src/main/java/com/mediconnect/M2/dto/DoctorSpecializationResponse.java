package com.mediconnect.M2.dto;

import java.util.List;
import java.util.Map;

public class DoctorSpecializationResponse {
    private final List<String> specializations;
    private final Map<String, List<DoctorSummary>> doctors;

    public DoctorSpecializationResponse(List<String> specializations, Map<String, List<DoctorSummary>> doctors) {
        this.specializations = specializations;
        this.doctors = doctors;
    }

    public List<String> getSpecializations() {
        return specializations;
    }

    public Map<String, List<DoctorSummary>> getDoctors() {
        return doctors;
    }
}
