package com.mediconnect.m1.dto;
import com.mediconnect.m1.Models.Role;

public class CreateStaffRequest {
     private String email;
    private String password;
    private Role role; // Only DOCTOR or ADMIN

    // --- DOCTOR DATA (For Doctors Table) ---
    private String fullName;
    private String specialization;

    // --- GETTERS AND SETTERS ---

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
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
}
