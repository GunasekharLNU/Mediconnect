package com.mediconnect.m1.dto;

import java.time.LocalDate;

import com.mediconnect.m1.Models.Gender;

public class PatientResolutionRequest {
    private Long userId;
    private String fullName;
    private LocalDate dob;
    private Gender gender;
    private String phone;
    private String bloodGroup;
    private String insurancePolicy;

    // Default Constructor
    public PatientResolutionRequest() {
    }

    // Parameterized Constructor
    public PatientResolutionRequest(Long userId, String fullName, LocalDate dob, Gender gender, String phone, String insurancePolicy) {
        this.userId = userId;
        this.fullName = fullName;
        this.dob = dob;
        this.gender = gender;
        this.phone = phone;
        this.insurancePolicy = insurancePolicy;
    }

    // --- Getters and Setters ---

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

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

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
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