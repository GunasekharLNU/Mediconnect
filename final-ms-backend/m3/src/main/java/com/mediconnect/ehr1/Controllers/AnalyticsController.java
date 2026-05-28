package com.mediconnect.ehr1.Controllers;

import com.mediconnect.ehr1.Repository.EhrRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics/ehr")
public class AnalyticsController {

    @Autowired private EhrRecordRepository ehrRepository;

    // --- Existing Visuals Endpoints ---

    @GetMapping("/recovery-rate")
    public Double getRecoveryRate() {
        Double rate = ehrRepository.getRecoveryRate();
        return (rate != null) ? rate : 0.0;
    }

    @GetMapping("/status-distribution")
    public List<Map<String, Object>> getStatusDistribution() {
        return ehrRepository.countByPatientStatusGroup();
    }

    @GetMapping("/monthly-recoveries")
    public List<Map<String, Object>> getMonthlyRecoveries() {
        return ehrRepository.getMonthlyRecoveries();
    }

    @GetMapping("/monthly-admitted")
    public List<Map<String, Object>> getMonthlyAdmitted() {
        return ehrRepository.getMonthlyAdmitted();
    }

    @GetMapping("/monthly-discharged")
    public List<Map<String, Object>> getMonthlyDischarged() {
        return ehrRepository.getMonthlyDischarged();
    }

    @GetMapping("/diagnosis-distribution")
    public List<Map<String, Object>> getDiagnosisDistribution() {
        return ehrRepository.getDiagnosisDistribution();
    }

    // --- NEW: Report Data Endpoints (Date Range) ---
    // NOTE: We convert LocalDate (Request) -> LocalDateTime (DB)
    // Start Date becomes 00:00:00, End Date becomes 23:59:59.999

    @GetMapping("/admitted-count")
    public long getAdmittedCount(
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ehrRepository.countAdmittedByDateRange(start.atStartOfDay(), end.atTime(LocalTime.MAX));
    }

    @GetMapping("/discharged-count")
    public long getDischargedCount(
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ehrRepository.countDischargedByDateRange(start.atStartOfDay(), end.atTime(LocalTime.MAX));
    }

    @GetMapping("/recovered-count")
    public long getRecoveredCount(
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ehrRepository.countRecoveredByDateRange(start.atStartOfDay(), end.atTime(LocalTime.MAX));
    }

    @GetMapping("/total-count")
    public long getTotalCount(
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ehrRepository.countTotalByDateRange(start.atStartOfDay(), end.atTime(LocalTime.MAX));
    }
}