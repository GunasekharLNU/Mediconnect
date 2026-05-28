package com.mediconnect.ehr1.Controllers;

import com.mediconnect.ehr1.Services.EhrService;
import com.mediconnect.ehr1.dto.EhrUpdateDto;
import com.mediconnect.ehr1.dto.PatientEhrDataDto;
import com.mediconnect.ehr1.dto.PatientSummaryDto;
import com.mediconnect.ehr1.dto.UpdateClinicalDto;
import com.mediconnect.ehr1.dto.UpdateStatusDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ehr")
public class EhrController {

    @Autowired
    private EhrService ehrService;


    @GetMapping("/dashboard")
    public ResponseEntity<List<PatientSummaryDto>> getDashboardData(@RequestParam Long doctorId) {
        List<PatientSummaryDto> data = ehrService.getDoctorDashboard(doctorId);
        return ResponseEntity.ok(data);
    }

    @PutMapping("update-status")
    public  ResponseEntity<String> staus(@RequestBody UpdateStatusDto request){
        ehrService.updateStatus(request);
       return ResponseEntity.ok("Status updated Successfully");
    }

    @GetMapping("/patient-ehr")
    public ResponseEntity<PatientEhrDataDto> patientEhr(@RequestParam Long patientId){
        PatientEhrDataDto data =  ehrService.getPatientEhr(patientId);
        return ResponseEntity.ok(data);
    }

    @PostMapping("/upsert-record")
    public ResponseEntity<String> diagnosis(@RequestBody EhrUpdateDto updatedData){
        ehrService.updateRecord(updatedData);

        String action = (updatedData.getRecordId() != null) ? "Updated" : "Created";
        return ResponseEntity.ok("Record " + action + " Successfully");
    }

    @PutMapping("/update-clinical")
    public ResponseEntity<String> updateClinical(@RequestBody UpdateClinicalDto request) {
        ehrService.updateClinical(request);
        return ResponseEntity.ok("Clinical data updated successfully");
    }

}


