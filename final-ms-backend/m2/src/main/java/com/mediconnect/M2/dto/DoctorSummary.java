package com.mediconnect.M2.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class DoctorSummary {
    private final Long id;

    @JsonProperty("full_name")
    private final String fullName;

    private final String email;

    public DoctorSummary(Long id, String fullName, String email) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }
}
