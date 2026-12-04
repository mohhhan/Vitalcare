package com.vitalcare.repository;

import com.vitalcare.model.MedicineReminder;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicineReminderRepository extends JpaRepository<MedicineReminder, Long> {
    List<MedicineReminder> findByPatientIdOrderByCreatedAtDesc(Long patientId);
    List<MedicineReminder> findByPatientIdAndStatusOrderByCreatedAtDesc(Long patientId, String status);
    Optional<MedicineReminder> findByIdAndPatientId(Long id, Long patientId);
    long countByPatientIdAndStatus(Long patientId, String status);
}
