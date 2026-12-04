package com.vitalcare.service;

import com.vitalcare.dto.RegistrationDto;
import com.vitalcare.model.Patient;

public interface AuthService {
    Patient registerPatient(RegistrationDto dto);
    Patient authenticate(String email, String rawPassword);
    Patient getPatientById(Long patientId);
}
