package com.mediconnect.Admin.Controllers;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@FeignClient(name = "Ehr-service")
public interface EhrAnalyticsClient {

    // --- KPI & Charts ---
    @GetMapping("/api/analytics/ehr/recovery-rate")
    Double getRecoveryRate();

    @GetMapping("/api/analytics/ehr/status-distribution")
    List<Map<String, Object>> getStatusDistribution();

    @GetMapping("/api/analytics/ehr/monthly-recoveries")
    List<Map<String, Object>> getMonthlyRecoveries();

    @GetMapping("/api/analytics/ehr/monthly-admitted")
    List<Map<String, Object>> getMonthlyAdmitted();

    @GetMapping("/api/analytics/ehr/monthly-discharged")
    List<Map<String, Object>> getMonthlyDischarged();

    @GetMapping("/api/analytics/ehr/diagnosis-distribution")
    List<Map<String, Object>> getDiagnosisDistribution();

    // --- Report Data (Date Ranges) ---

    @GetMapping("/api/analytics/ehr/admitted-count")
    long getAdmittedCount(
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end
    );

    @GetMapping("/api/analytics/ehr/discharged-count")
    long getDischargedCount(
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end
    );

    @GetMapping("/api/analytics/ehr/recovered-count")
    long getRecoveredCount(
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end
    );

    @GetMapping("/api/analytics/ehr/total-count")
    long getTotalCount(
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end
    );
}