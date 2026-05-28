package com.mediconnect.Admin.dto;

public class AnalyticsRequestDto {
    private String period;      // Fixed typo: peroid -> period
    private String department;  // Fixed typo: departmant -> department
    private String patientType;
    private String metric;

    // No-Args Constructor (Required for JSON serialization)
    public AnalyticsRequestDto() {}

    // All-Args Constructor
    public AnalyticsRequestDto(String period, String department, String patientType, String metric) {
        this.period = period;
        this.department = department;
        this.patientType = patientType;
        this.metric = metric;
    }

    // --- Getters and Setters ---

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPatientType() {
        return patientType;
    }

    public void setPatientType(String patientType) {
        this.patientType = patientType;
    }

    public String getMetric() {
        return metric;
    }

    public void setMetric(String metric) {
        this.metric = metric;
    }
}