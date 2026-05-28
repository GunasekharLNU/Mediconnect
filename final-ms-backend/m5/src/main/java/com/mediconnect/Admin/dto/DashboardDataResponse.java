package com.mediconnect.Admin.dto;
import java.util.List;
import java.util.Map;

public class DashboardDataResponse {

    // --- 1. Top Cards (KPIs) ---
    private long totalPatients;
    private long totalAppointments;
    private double recoveryRate;
    private double readmissionRate;

    // --- 2. Graphs ---
    // For Pie Chart: { "IN_PERSON": 65, "VIRTUAL": 35 }
    private Map<String, Long> appointmentDistribution;

    // For Line Graph: [ { "month": "Jan", "recovered": 20, "readmitted": 5 }, ... ]
    private List<Map<String, Object>> monthlyTrends;

    // For Bottom Bar: { "ADMITTED": 30, "DISCHARGED": 70 }
    private Map<String, Long> patientStatusDistribution;

    // --- Getters and Setters ---
    public long getTotalPatients() { return totalPatients; }
    public void setTotalPatients(long totalPatients) { this.totalPatients = totalPatients; }

    public long getTotalAppointments() { return totalAppointments; }
    public void setTotalAppointments(long totalAppointments) { this.totalAppointments = totalAppointments; }

    public double getRecoveryRate() { return recoveryRate; }
    public void setRecoveryRate(double recoveryRate) { this.recoveryRate = recoveryRate; }

    public double getReadmissionRate() { return readmissionRate; }
    public void setReadmissionRate(double readmissionRate) { this.readmissionRate = readmissionRate; }

    public Map<String, Long> getAppointmentDistribution() { return appointmentDistribution; }
    public void setAppointmentDistribution(Map<String, Long> appointmentDistribution) { this.appointmentDistribution = appointmentDistribution; }

    public List<Map<String, Object>> getMonthlyTrends() { return monthlyTrends; }
    public void setMonthlyTrends(List<Map<String, Object>> monthlyTrends) { this.monthlyTrends = monthlyTrends; }

    public Map<String, Long> getPatientStatusDistribution() { return patientStatusDistribution; }
    public void setPatientStatusDistribution(Map<String, Long> patientStatusDistribution) { this.patientStatusDistribution = patientStatusDistribution; }
}
