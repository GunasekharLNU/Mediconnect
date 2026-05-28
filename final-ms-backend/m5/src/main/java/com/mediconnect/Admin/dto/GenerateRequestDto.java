package com.mediconnect.Admin.dto;

import java.time.LocalDate;

public class GenerateRequestDto {
    private String frequency; // "DAILY", "WEEKLY", "MONTHLY"
    private LocalDate selectedDate;

    // Getters & Setters
    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }
    public LocalDate getSelectedDate() { return selectedDate; }
    public void setSelectedDate(LocalDate selectedDate) { this.selectedDate = selectedDate; }
}
