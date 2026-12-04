package com.vitalcare.repository;

import com.vitalcare.model.MedicineOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicineOrderItemRepository extends JpaRepository<MedicineOrderItem, Long> {
}
