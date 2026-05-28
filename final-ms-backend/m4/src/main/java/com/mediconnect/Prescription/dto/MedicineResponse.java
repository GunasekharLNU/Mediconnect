package com.mediconnect.Prescription.dto;

public class MedicineResponse {

    private Long id;
    private String name;

    // Default Constructor
    public MedicineResponse() {}

    // Parameterized Constructor
    public MedicineResponse(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    // --- Getters and Setters ---
    // These are required for Swagger and Jackson JSON serialization

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}