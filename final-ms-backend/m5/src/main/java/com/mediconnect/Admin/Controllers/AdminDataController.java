package com.mediconnect.Admin.Controllers;

import com.mediconnect.Admin.Models.ReportSchema;
import com.mediconnect.Admin.Services.AdminDataService;
import com.mediconnect.Admin.dto.AnalyticsRequestDto;
import com.mediconnect.Admin.dto.AnalyticsResponseDto;
import com.mediconnect.Admin.dto.DashboardDataResponse;
import com.mediconnect.Admin.dto.GenerateRequestDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminDataController {

    @Autowired
    private AdminDataService adminService;

    @GetMapping("/reports")
    public List<ReportSchema> getAllReports() {
        return adminService.getAllReports();
    }

    @PostMapping("/generate")
    public ResponseEntity<String> createReport(@RequestBody GenerateRequestDto report) {
        adminService.setReport(report);
        return ResponseEntity.ok("Report Generated successfully");
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardDataResponse> getDashboardStats() {
        // Call the service to aggregate all data
        DashboardDataResponse dashboardData = adminService.getFullDashboardStats();
        return ResponseEntity.ok(dashboardData);
    }

    @PostMapping("/Analytics")
    public ResponseEntity<AnalyticsResponseDto> AnalyticsData(@RequestBody AnalyticsRequestDto request){
        return ResponseEntity.ok
                (adminService.
                        getAnalyticsData(
                            request.getPeriod(),
                            request.getPatientType(),
                            request.getDepartment(),
                            request.getMetric())) ;
    }
}
