package com.mediconnect.m1.dto;

import java.time.LocalDate;

import com.mediconnect.m1.Models.Gender;

public class PatientDTO {
    private Long id;
    private String fullName;
    private LocalDate dob;
    private Gender gender;
    private Long userId; // The ID of the primary account holder
    private String phone;
    private String insurancePolicy;
    private String bloodGroup;

    // --- Constructors ---

    public PatientDTO() {
    }

    public PatientDTO(String fullName, LocalDate dob, Gender gender, Long userId, String phone, String insurancePolicy, String bloodGroup) {
        this.fullName = fullName;
        this.dob = dob;
        this.gender = gender;
        this.userId = userId;
        this.phone = phone;
        this.insurancePolicy = insurancePolicy;
        this.bloodGroup = bloodGroup;
    }

    public PatientDTO(Long id, String fullName, LocalDate dob, Gender gender, Long userId, String phone, String insurancePolicy, String bloodGroup) {
        this.id = id;
        this.fullName = fullName;
        this.dob = dob;
        this.gender = gender;
        this.userId = userId;
        this.phone = phone;
        this.insurancePolicy = insurancePolicy;
        this.bloodGroup = bloodGroup;
    }

    // --- Getters and Setters ---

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

    public String getInsurancePolicy() {
        return insurancePolicy;
    }

    public void setInsurancePolicy(String insurancePolicy) {
        this.insurancePolicy = insurancePolicy;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }
}
