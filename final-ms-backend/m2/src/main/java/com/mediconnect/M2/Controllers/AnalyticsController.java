package com.mediconnect.M2.Controllers;

import com.mediconnect.M2.Models.VisitNature;
import com.mediconnect.M2.Repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics/appointments")
public class AnalyticsController {

    @Autowired private AppointmentRepository appointmentRepository;

    // --- Existing Endpoints ---

    @GetMapping("/count")
    public long getTotalAppointments() {
        return appointmentRepository.count();
    }

    @GetMapping("/readmission-count")
    public long getReadmissionCount() {
        return appointmentRepository.countByVisitNature(VisitNature.FOLLOW_UP);
    }

    @GetMapping("/mode-distribution")
    public List<Map<String, Object>> getModeDistribution() {
        return appointmentRepository.countByModeGroup();
    }

    @GetMapping("/monthly-readmissions")
    public List<Map<String, Object>> getMonthlyReadmissions() {
        return appointmentRepository.getMonthlyReadmissions();
    }

    // --- NEW: Date Range Endpoints for Reports ---

    @GetMapping("/count-by-range")
    public long getAppointmentCountsByRange(
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return appointmentRepository.countByDateRange(start, end);
    }

    @GetMapping("/followups-by-range")
    public long getFollowUpCountsByRange(
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return appointmentRepository.countFollowUpsByDateRange(start, end);
    }
}