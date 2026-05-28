package com.mediconnect.Prescription.dto;

import java.time.LocalDate;

public class PatientDTO {

    private Long id;
    private String fullName;
    private LocalDate dob;
    private String gender; // M1 returns this as an Enum name (String)
    private String phone;
    private Long userId;
    private String bloodGroup;

    // --- Constructors ---

    public PatientDTO() {
    }

    public PatientDTO(Long id, String fullName, LocalDate dob, String gender, String phone, Long userId) {
        this.id = id;
        this.fullName = fullName;
        this.dob = dob;
        this.gender = gender;
        this.phone = phone;
        this.userId = userId;
    }

    public PatientDTO(Long id, String fullName, LocalDate dob, String gender, String phone, Long userId, String bloodGroup) {
        this.id = id;
        this.fullName = fullName;
        this.dob = dob;
        this.gender = gender;
        this.phone = phone;
        this.userId = userId;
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

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }
}