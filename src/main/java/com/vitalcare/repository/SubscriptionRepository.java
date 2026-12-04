package com.vitalcare.repository;

import com.vitalcare.model.Subscription;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    List<Subscription> findByPatientIdOrderBySubscribedAtDesc(Long patientId);
    boolean existsByPatientIdAndStatus(Long patientId, String status);
}
