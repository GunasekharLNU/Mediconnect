package com.mediconnect.M2.dto;

import java.time.LocalDate;

public class PatientDTO {
    private String fullName;
    private LocalDate dob;
    private String gender;
    private Long userId; // The ID of the primary account holder
    private String phone;
    private String bloodGroup;

    private String insurancePolicy;

    // --- Constructors ---

    public PatientDTO() {
    }

    public PatientDTO(String fullName, LocalDate dob, String gender, Long userId, String phone, String bloodGroup ,String insurancePolicy) {
        this.fullName = fullName;
        this.dob = dob;
        this.gender = gender;
        this.userId = userId;
        this.phone = phone;
        this.bloodGroup = bloodGroup;
        this.insurancePolicy = insurancePolicy;
    }

    // --- Getters and Setters ---

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public LocalDate getDob() {
        return dob;
    }

    public void setDob(LocalDate dob) {
        this.dob = dob;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup){ this.bloodGroup = bloodGroup;}

    public String getInsurancePolicy() {
        return insurancePolicy;
    }

    public void setInsurancePolicy(String insurancePolicy) {
        this.insurancePolicy = insurancePolicy;
    }
}
