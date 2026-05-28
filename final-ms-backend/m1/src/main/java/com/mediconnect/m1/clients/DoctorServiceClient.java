package com.mediconnect.m1.clients;

import com.mediconnect.m1.dto.DoctorCreateRequest;
import com.mediconnect.m1.dto.DoctorDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "appointment-service")
public interface DoctorServiceClient {

    @PostMapping("/api/appointments/doctors")
    DoctorDTO createDoctor(@RequestBody DoctorCreateRequest request);
}
