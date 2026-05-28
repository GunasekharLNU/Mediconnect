package com.mediconnect.Admin.Controllers;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

// Connects to Module 1 (User Service) running on port 8081
@FeignClient(name = "auth-service")
public interface PatientClient {

    // You must ensure Module 1 has a Controller with this matching endpoint!
    @GetMapping("/api/auth/count")
    long getTotalPatients();
}