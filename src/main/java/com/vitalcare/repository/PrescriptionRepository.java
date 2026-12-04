package com.vitalcare.repository;

import com.vitalcare.model.Prescription;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    List<Prescription> findByPatientIdOrderByPrescriptionDateDesc(Long patientId);
    Optional<Prescription> findByIdAndPatientId(Long id, Long patientId);
    Optional<Prescription> findByQrCodeTokenAndPatientId(String qrCodeToken, Long patientId);
    long countByPatientId(Long patientId);
}
