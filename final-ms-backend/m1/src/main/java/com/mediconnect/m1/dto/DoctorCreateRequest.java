package com.mediconnect.m1.dto;

public class DoctorCreateRequest {
    private Long id;
    private String fullName;
    private String specialization;
    private String email;

    public DoctorCreateRequest() {
    }

    public DoctorCreateRequest(Long id, String fullName, String specialization, String email) {
        this.id = id;
        this.fullName = fullName;
        this.specialization = specialization;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
