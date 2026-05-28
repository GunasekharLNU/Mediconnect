package com.mediconnect.Admin.Controllers;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@FeignClient(name = "appointment-service")
public interface AppointmentAnalyticsClient {

    // --- KPI & Charts (Existing) ---

    @GetMapping("/api/analytics/appointments/count")
    long getTotalAppointments();

    @GetMapping("/api/analytics/appointments/readmission-count")
    long getReadmissionCount();

    @GetMapping("/api/analytics/appointments/mode-distribution")
    List<Map<String, Object>> getModeDistribution();

    @GetMapping("/api/analytics/appointments/monthly-readmissions")
    List<Map<String, Object>> getMonthlyReadmissions();

    // --- Report Data (New Date Ranges) ---

    @GetMapping("/api/analytics/appointments/count-by-range")
    long getAppointmentCountsByRange(
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end
    );

    @GetMapping("/api/analytics/appointments/followups-by-range")
    long getFollowUpCountsByRange(
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end
    );
}