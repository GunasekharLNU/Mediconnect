package com.mediconnect.m1.dto;

public class LoginRequest {
    private String email;
    private String password;
    private String role; // Added role field (e.g., "DOCTOR", "PATIENT", "ADMIN")

    // Default Constructor
    public LoginRequest() {}

    // Parameterized Constructor (Optional but useful for testing)
    public LoginRequest(String email, String password, String role) {
        this.email = email;
        this.password = password;
        this.role = role;
    }

    // Getters and Setters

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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}