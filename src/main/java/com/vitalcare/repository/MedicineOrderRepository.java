package com.vitalcare.repository;

import com.vitalcare.model.MedicineOrder;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicineOrderRepository extends JpaRepository<MedicineOrder, Long> {
    List<MedicineOrder> findByPatientIdOrderByOrderedAtDesc(Long patientId);
    Optional<MedicineOrder> findByIdAndPatientId(Long id, Long patientId);
    long countByPatientId(Long patientId);
}
