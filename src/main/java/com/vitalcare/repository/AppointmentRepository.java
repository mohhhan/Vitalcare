package com.vitalcare.repository;

import com.vitalcare.model.Appointment;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientIdOrderByAppointmentDateAscAppointmentTimeAsc(Long patientId);
    Optional<Appointment> findByIdAndPatientId(Long id, Long patientId);
    long countByPatientId(Long patientId);
}
