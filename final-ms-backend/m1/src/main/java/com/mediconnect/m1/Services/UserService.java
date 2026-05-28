package com.mediconnect.m1.Services;

import com.mediconnect.m1.Models.Gender;
import com.mediconnect.m1.Models.Patient;
import com.mediconnect.m1.Models.Role;
import com.mediconnect.m1.Models.Users;
import com.mediconnect.m1.Repository.PatientRepository;
import com.mediconnect.m1.Repository.UserRepository;
import com.mediconnect.m1.dto.RegisterRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PatientRepository patientRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void register(RegisterRequest request) {

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("Passwords do not match");
        }

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        // 1️⃣ Create User
        Users user = new Users();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.PATIENT);

        user = userRepository.save(user);

        // 2️⃣ Create Primary Patient
        Patient patient = new Patient();
        patient.setFullName(request.getFullName());
        patient.setPhone(request.getPhone());
        patient.setGender(Gender.valueOf(request.getGender()));
        patient.setDob(request.getDob());
        patient.setInsurancePolicy(request.getInsurancePolicy());
        patient.setUser(user);
        patient.setBloodGroup(request.getBloodGroup());
        patient.setPrimary(true);

        patientRepository.save(patient);
    }
}
