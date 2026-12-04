package com.vitalcare.service;

import com.vitalcare.dto.OrderSummaryDto;
import com.vitalcare.model.Medicine;
import com.vitalcare.model.MedicineOrder;
import com.vitalcare.model.Patient;
import com.vitalcare.model.Subscription;
import java.util.List;
import java.util.Map;

public interface MedicineOrderService {
    List<Medicine> getAllMedicines();
    OrderSummaryDto calculateOrderSummary(Map<Long, Integer> cart, Long patientId);
    MedicineOrder placeOrder(Patient patient, Map<Long, Integer> cart);
    List<MedicineOrder> getOrderHistory(Long patientId);
    Subscription subscribeChronicCare(Patient patient, String planName, String conditionFocus);
    List<Subscription> getSubscriptions(Long patientId);
    boolean hasActiveSubscription(Long patientId);
}
