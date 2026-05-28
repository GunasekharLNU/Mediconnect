package com.mediconnect.Admin.dto;

import java.util.List;

public class AnalyticsResponseDto {
    private List<RecoveryReadmissionTrendDto> recoveryVsReadmissionTrend;
    private List<InOutTrendDto> inVsOutTrend;
    private List<DiseaseReadmissionTrendDto> readmissionByDisease;


    // --- Constructors ---
    public AnalyticsResponseDto() {}

    public AnalyticsResponseDto(List<RecoveryReadmissionTrendDto> recoveryVsReadmissionTrend,
                                List<InOutTrendDto> inVsOutTrend,
                                List<DiseaseReadmissionTrendDto> readmissionByDisease) {
        this.recoveryVsReadmissionTrend = recoveryVsReadmissionTrend;
        this.inVsOutTrend = inVsOutTrend;
        this.readmissionByDisease = readmissionByDisease;
    }

    // --- Getters and Setters ---
    public List<RecoveryReadmissionTrendDto> getRecoveryVsReadmissionTrend() {
        return recoveryVsReadmissionTrend;
    }

    public void setRecoveryVsReadmissionTrend(List<RecoveryReadmissionTrendDto> recoveryVsReadmissionTrend) {
        this.recoveryVsReadmissionTrend = recoveryVsReadmissionTrend;
    }

    public List<InOutTrendDto> getInVsOutTrend() {
        return inVsOutTrend;
    }

    public void setInVsOutTrend(List<InOutTrendDto> inVsOutTrend) {
        this.inVsOutTrend = inVsOutTrend;
    }

    public List<DiseaseReadmissionTrendDto> getReadmissionByDisease() {
        return readmissionByDisease;
    }

    public void setReadmissionByDisease(List<DiseaseReadmissionTrendDto> readmissionByDisease) {
        this.readmissionByDisease = readmissionByDisease;
    }



    // ==========================================
    // INNER DTO CLASSES (For JSON Structure)
    // ==========================================

    public static class RecoveryReadmissionTrendDto {
        private String month;
        private double recoveryRate;
        private double readmissionRate;

        public RecoveryReadmissionTrendDto(String month, double recoveryRate, double readmissionRate) {
            this.month = month;
            this.recoveryRate = recoveryRate;
            this.readmissionRate = readmissionRate;
        }

        // Getters & Setters
        public String getMonth() { return month; }
        public void setMonth(String month) { this.month = month; }
        public double getRecoveryRate() { return recoveryRate; }
        public void setRecoveryRate(double recoveryRate) { this.recoveryRate = recoveryRate; }
        public double getReadmissionRate() { return readmissionRate; }
        public void setReadmissionRate(double readmissionRate) { this.readmissionRate = readmissionRate; }
    }

    public static class InOutTrendDto {
        private String month;
        private int inPatients;
        private int outPatients;

        public InOutTrendDto(String month, int inPatients, int outPatients) {
            this.month = month;
            this.inPatients = inPatients;
            this.outPatients = outPatients;
        }

        // Getters & Setters
        public String getMonth() { return month; }
        public void setMonth(String month) { this.month = month; }
        public int getInPatients() { return inPatients; }
        public void setInPatients(int inPatients) { this.inPatients = inPatients; }
        public int getOutPatients() { return outPatients; }
        public void setOutPatients(int outPatients) { this.outPatients = outPatients; }
    }

    public static class DiseaseReadmissionTrendDto {
        private String diseaseName;
        private double readmissionRate;

        public DiseaseReadmissionTrendDto(String diseaseName, double readmissionRate) {
            this.diseaseName = diseaseName;
            this.readmissionRate = readmissionRate;
        }

        // Getters & Setters
        public String getDiseaseName() { return diseaseName; }
        public void setDiseaseName(String diseaseName) { this.diseaseName = diseaseName; }
        public double getReadmissionRate() { return readmissionRate; }
        public void setReadmissionRate(double readmissionRate) { this.readmissionRate = readmissionRate; }
    }
}