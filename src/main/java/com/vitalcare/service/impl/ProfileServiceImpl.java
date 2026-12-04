package com.vitalcare.service.impl;

import com.vitalcare.dto.HealthSummaryDto;
import com.vitalcare.dto.ProfileUpdateDto;
import com.vitalcare.exception.ResourceNotFoundException;
import com.vitalcare.model.Patient;
import com.vitalcare.repository.AppointmentRepository;
import com.vitalcare.repository.MedicineOrderRepository;
import com.vitalcare.repository.MedicineReminderRepository;
import com.vitalcare.repository.PatientRepository;
import com.vitalcare.repository.PrescriptionRepository;
import com.vitalcare.service.ProfileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileServiceImpl implements ProfileService {

    private final PatientRepository patientRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final MedicineReminderRepository reminderRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicineOrderRepository orderRepository;

    public ProfileServiceImpl(PatientRepository patientRepository,
                              PrescriptionRepository prescriptionRepository,
                              MedicineReminderRepository reminderRepository,
                              AppointmentRepository appointmentRepository,
                              MedicineOrderRepository orderRepository) {
        this.patientRepository = patientRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.reminderRepository = reminderRepository;
        this.appointmentRepository = appointmentRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional
    public Patient updateProfile(Long patientId, ProfileUpdateDto dto) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient record not found."));

        patient.setFullName(dto.getFullName().trim());
        patient.setAge(dto.getAge());
        patient.setGender(dto.getGender());
        patient.setBloodGroup(dto.getBloodGroup());
        patient.setMobileNumber(dto.getMobileNumber().trim());
        patient.setMedicalConditions(
                dto.getMedicalConditions() == null || dto.getMedicalConditions().isBlank()
                        ? "None reported"
                        : dto.getMedicalConditions().trim()
        );
        return patientRepository.save(patient);
    }

    @Override
    public HealthSummaryDto getHealthSummary(Long patientId) {
        long prescriptions = prescriptionRepository.countByPatientId(patientId);
        long activeReminders = reminderRepository.countByPatientIdAndStatus(patientId, "Pending");
        long consultations = appointmentRepository.countByPatientId(patientId);
        long orders = orderRepository.countByPatientId(patientId);

        // Demonstration health score calculated from engagement
        int healthScore = Math.min(98, 78 + (int) Math.min(10, consultations * 2) + (int) Math.min(10, prescriptions * 2));
        return new HealthSummaryDto(prescriptions, activeReminders, consultations, orders, healthScore);
    }
}
