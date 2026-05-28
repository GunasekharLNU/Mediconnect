package com.mediconnect.m1.Services;

import com.mediconnect.m1.Models.Patient;
import com.mediconnect.m1.Models.Users;
import com.mediconnect.m1.Repository.PatientRepository;
import com.mediconnect.m1.Repository.UserRepository;
import com.mediconnect.m1.clients.DoctorServiceClient;
import com.mediconnect.m1.dto.CreateStaffRequest;
import com.mediconnect.m1.dto.DoctorCreateRequest;
import com.mediconnect.m1.dto.DoctorDTO;
import com.mediconnect.m1.dto.LoginRequest;
import com.mediconnect.m1.dto.LoginRespnse;
import com.mediconnect.m1.dto.PasswordRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
import com.mediconnect.m1.Models.Role;

import java.util.List;
import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final DoctorServiceClient doctorServiceClient;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       DoctorServiceClient doctorServiceClient) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.doctorServiceClient = doctorServiceClient;
    }

    @Autowired
    private PatientRepository patientRepository;

    public LoginRespnse login(LoginRequest request) {
        // 1. Find the user by Email
        Users user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email"));

        // 2. Validate Password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        // 3. NEW: Validate Role
        // We compare the role in the database with the role sent from the Frontend.
        // We use 'equalsIgnoreCase' so "DOCTOR" and "Doctor" both work.
        if (!user.getRole().name().equalsIgnoreCase(request.getRole())) {
            throw new RuntimeException("Access Denied: This account is registered as " + user.getRole().name());
        }

        // 4. Return Successful Response
        if(user.getRole().name().equalsIgnoreCase(String.valueOf(Role.PATIENT))){
            Optional<Patient> p = patientRepository.findByUserAndIsPrimaryTrue(user);
            System.out.print("patient found :- "+p.get().getId());
            return new LoginRespnse(
                    user.getId(),
                    user.getEmail(),
                    user.getRole().name(),
                    p.get().getId()
            );
        }
        System.out.println("the box doesn;t got executed");
        return new LoginRespnse(
                user.getId(),
                user.getEmail(),
                user.getRole().name(),
                userRepository.count()
        );

    }



    public void updatePassword(PasswordRequest request){
        Users user = userRepository.findByEmail(request.getEmail()).orElseThrow(()-> new RuntimeException("User not Found"));

        if (!java.util.Objects.equals(request.getNewPassword(), request.getConfirmPassword())) {
            throw new RuntimeException("Passwords do not match!");
        }
        // 3. Set the new password
        // If using Spring Security, use: user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        String encodedPassword = passwordEncoder.encode(request.getNewPassword());
        user.setPassword(encodedPassword);

        // 4. Save the updated user
        userRepository.save(user);
    }


    @Transactional
    public String createStaff(CreateStaffRequest request) {

        // 1. Validations
        if (request.getRole() == Role.PATIENT) {
            throw new RuntimeException("Error: This API is for Staff creation only.");
        }
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Error: Email " + request.getEmail() + " is already in use!");
        }

        // 2. Create User (Standard JPA)
        Users user = new Users();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());

        Users savedUser = userRepository.save(user); // Generates ID

        // 3. Create Doctor via Appointment Service (Module 2)
        if (request.getRole() == Role.DOCTOR) {
            DoctorCreateRequest doctorRequest = new DoctorCreateRequest(
                    savedUser.getId(),
                    request.getFullName(),
                    request.getSpecialization(),
                    savedUser.getEmail()
            );

            DoctorDTO createdDoctor = doctorServiceClient.createDoctor(doctorRequest);
            return "Doctor created successfully with ID: " + createdDoctor.getId();
        }

        return "Admin created successfully with ID: " + savedUser.getId();
    }
}