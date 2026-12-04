package com.vitalcare.service.impl;

import com.vitalcare.dto.RegistrationDto;
import com.vitalcare.exception.DuplicateEmailException;
import com.vitalcare.exception.InvalidCredentialsException;
import com.vitalcare.exception.ResourceNotFoundException;
import com.vitalcare.model.Patient;
import com.vitalcare.repository.PatientRepository;
import com.vitalcare.service.AuthService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final PatientRepository patientRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthServiceImpl(PatientRepository patientRepository, BCryptPasswordEncoder passwordEncoder) {
        this.patientRepository = patientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public Patient registerPatient(RegistrationDto dto) {
        String normalizedEmail = dto.getEmail().trim().toLowerCase();
        if (patientRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateEmailException("An account with email '" + normalizedEmail + "' already exists.");
        }

        List<String> conditions = new ArrayList<>();
        if (dto.getSelectedConditions() != null) {
            for (String c : dto.getSelectedConditions()) {
                if (c != null && !c.isBlank() && !"Other".equalsIgnoreCase(c)) {
                    conditions.add(c.trim());
                }
            }
        }
        if (dto.getOtherCondition() != null && !dto.getOtherCondition().isBlank()) {
            conditions.add(dto.getOtherCondition().trim());
        }
        String joinedConditions = conditions.isEmpty() ? "None reported" : String.join(", ", conditions);

        Patient patient = new Patient(
                dto.getFullName().trim(),
                normalizedEmail,
                passwordEncoder.encode(dto.getPassword()),
                dto.getAge(),
                dto.getGender(),
                dto.getBloodGroup(),
                dto.getMobileNumber().trim(),
                joinedConditions
        );
        return patientRepository.save(patient);
    }

    @Override
    public Patient authenticate(String email, String rawPassword) {
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase();
        Patient patient = patientRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email address or password."));

        if (!passwordEncoder.matches(rawPassword, patient.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid email address or password.");
        }
        return patient;
    }

    @Override
    public Patient getPatientById(Long patientId) {
        return patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient record not found."));
    }
}
