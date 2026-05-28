package com.mediconnect.m1.Controllers;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mediconnect.m1.Models.Patient;
import com.mediconnect.m1.Models.Users;
import com.mediconnect.m1.Repository.PatientRepository;
import com.mediconnect.m1.Repository.UserRepository;
import com.mediconnect.m1.Services.AuthService;
import com.mediconnect.m1.Services.UserService;
import com.mediconnect.m1.dto.LoginRequest;
import com.mediconnect.m1.dto.LoginRespnse;
import com.mediconnect.m1.dto.PasswordRequest;
import com.mediconnect.m1.dto.PatientDTO;
import com.mediconnect.m1.dto.PatientResolutionRequest;
import com.mediconnect.m1.dto.RegisterRequest;
import com.mediconnect.m1.dto.CreateStaffRequest;

import jakarta.transaction.Transactional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PatientRepository patientRepository;


    public AuthController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }



    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        userService.register(request);
        return ResponseEntity.ok("Registration successful");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request){
        LoginRespnse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("reset-password")
    public ResponseEntity<String> password(@RequestBody PasswordRequest request){
        authService.updatePassword(request);
        return ResponseEntity.ok("Password Changed Successfully");
    }


    @PostMapping("/resolve")
    @Transactional
    public Long resolvePatient(@RequestBody PatientResolutionRequest request) {

        // 1. Validate the Parent User exists (Module 1 owns this data)
        Users parentUser = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User " + request.getUserId() + " not found"));

        // 2. Check for Duplicates (The logic you previously had in Module 2)
        Optional<Patient> existing = patientRepository.findByUserAndFullNameAndDob(
                parentUser,
                request.getFullName(),
                request.getDob()
        );

        if (existing.isPresent()) {
            return existing.get().getId(); // RETURN EXISTING ID
        }

        // 3. Create New if Not Found
        Patient newPatient = new Patient();
        newPatient.setFullName(request.getFullName());
        newPatient.setDob(request.getDob());
        newPatient.setGender(request.getGender()); // Ensure Enum matching
        newPatient.setPhone(request.getPhone());
    newPatient.setInsurancePolicy(request.getInsurancePolicy());
        newPatient.setUser(parentUser);
        newPatient.setPrimary(false); // Assumed dependent since it's being resolved

        newPatient = patientRepository.save(newPatient);

        return newPatient.getId(); // RETURN NEW ID
    }

    @GetMapping("/{id}/exists")
    public boolean doesUserExist(@PathVariable Long id) {
        return userRepository.existsById(id);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PatientDTO> getPatientDetails(@PathVariable Long id) {
        // First, find the user by the userId from login
        Users user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Then, find the primary patient linked to this user
        return patientRepository.findByUserAndIsPrimaryTrue(user)
                .map(patient -> new PatientDTO(
                        patient.getFullName(),
                        patient.getDob(),
                        patient.getGender(),
            patient.getUser().getId(),
            patient.getPhone(),
            patient.getInsurancePolicy(),
            patient.getBloodGroup()
                ))
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new RuntimeException("Patient profile not found for this user"));
    }

    //for admin-specific
    @GetMapping("/count")
    public long getTotalPatientCount() {
        return patientRepository.count();
    }


    @PostMapping("/create-staff")
    public ResponseEntity<String> createStaff(@RequestBody CreateStaffRequest request) {
        try {
            String result = authService.createStaff(request);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }




}
