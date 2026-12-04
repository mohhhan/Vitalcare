package com.vitalcare.service;

import com.vitalcare.dto.HealthSummaryDto;
import com.vitalcare.dto.ProfileUpdateDto;
import com.vitalcare.model.Patient;

public interface ProfileService {
    Patient updateProfile(Long patientId, ProfileUpdateDto dto);
    HealthSummaryDto getHealthSummary(Long patientId);
}
