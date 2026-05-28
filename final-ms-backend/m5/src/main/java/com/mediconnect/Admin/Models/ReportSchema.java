package com.mediconnect.Admin.Models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "reports")
public class ReportSchema {

    @Id
    @Column(name = "report_id")
    private String id; // Example: "RPT-1045"

    @Column(name = "period")
    private String period;

    @Column(name = "rate_recovery")
    private Integer rateRecovery;

    @Column(name = "rate_readmission")
    private Integer rateReadmission;

    @Column(name = "in_patients")
    private Integer inPatients;

    @Column(name = "out_patients")
    private Integer outPatients;

    @Column(name = "generated_date")
    private LocalDateTime generatedDate;

    // --- Constructors ---

    // No-Args Constructor (Required by JPA)
    public ReportSchema() {
    }

    // All-Args Constructor
    public ReportSchema(String id, String period, Integer rateRecovery, Integer rateReadmission, Integer inPatients, Integer outPatients, LocalDateTime generatedDate) {
        this.id = id;
        this.period = period;
        this.rateRecovery = rateRecovery;
        this.rateReadmission = rateReadmission;
        this.inPatients = inPatients;
        this.outPatients = outPatients;
        this.generatedDate = generatedDate;
    }

    // --- Getters and Setters ---

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public Integer getRateRecovery() {
        return rateRecovery;
    }

    public void setRateRecovery(Integer rateRecovery) {
        this.rateRecovery = rateRecovery;
    }

    public Integer getRateReadmission() {
        return rateReadmission;
    }

    public void setRateReadmission(Integer rateReadmission) {
        this.rateReadmission = rateReadmission;
    }

    public Integer getInPatients() {
        return inPatients;
    }

    public void setInPatients(Integer inPatients) {
        this.inPatients = inPatients;
    }

    public Integer getOutPatients() {
        return outPatients;
    }

    public void setOutPatients(Integer outPatients) {
        this.outPatients = outPatients;
    }

    public LocalDateTime getGeneratedDate() {
        return generatedDate;
    }

    public void setGeneratedDate(LocalDateTime generatedDate) {
        this.generatedDate = generatedDate;
    }
}