package com.vitalcare.service.impl;

import com.vitalcare.dto.CartItemDto;
import com.vitalcare.dto.OrderSummaryDto;
import com.vitalcare.exception.ResourceNotFoundException;
import com.vitalcare.model.Medicine;
import com.vitalcare.model.MedicineOrder;
import com.vitalcare.model.MedicineOrderItem;
import com.vitalcare.model.Patient;
import com.vitalcare.model.Subscription;
import com.vitalcare.repository.MedicineOrderRepository;
import com.vitalcare.repository.MedicineRepository;
import com.vitalcare.repository.SubscriptionRepository;
import com.vitalcare.service.MedicineOrderService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MedicineOrderServiceImpl implements MedicineOrderService {

    private static final BigDecimal DISCOUNT_RATE = new BigDecimal("0.20");

    private final MedicineRepository medicineRepository;
    private final MedicineOrderRepository orderRepository;
    private final SubscriptionRepository subscriptionRepository;

    public MedicineOrderServiceImpl(MedicineRepository medicineRepository,
                                    MedicineOrderRepository orderRepository,
                                    SubscriptionRepository subscriptionRepository) {
        this.medicineRepository = medicineRepository;
        this.orderRepository = orderRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    @Override
    public List<Medicine> getAllMedicines() {
        return medicineRepository.findAll();
    }

    @Override
    public OrderSummaryDto calculateOrderSummary(Map<Long, Integer> cart, Long patientId) {
        List<CartItemDto> items = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        if (cart != null) {
            for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
                if (entry.getValue() != null && entry.getValue() > 0) {
                    Medicine med = medicineRepository.findById(entry.getKey()).orElse(null);
                    if (med != null) {
                        CartItemDto item = new CartItemDto(med, entry.getValue());
                        items.add(item);
                        subtotal = subtotal.add(item.getLineTotal());
                    }
                }
            }
        }

        boolean subscribed = hasActiveSubscription(patientId);
        BigDecimal discount = subscribed
                ? subtotal.multiply(DISCOUNT_RATE).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        BigDecimal finalTotal = subtotal.subtract(discount).setScale(2, RoundingMode.HALF_UP);
        return new OrderSummaryDto(items, subtotal.setScale(2, RoundingMode.HALF_UP), discount, finalTotal, subscribed);
    }

    @Override
    @Transactional
    public MedicineOrder placeOrder(Patient patient, Map<Long, Integer> cart) {
        OrderSummaryDto summary = calculateOrderSummary(cart, patient.getId());
        if (summary.getItems().isEmpty()) {
            throw new IllegalArgumentException("Your medicine cart is empty.");
        }

        MedicineOrder order = new MedicineOrder();
        order.setOrderCode("VC-ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setPatient(patient);
        order.setSubtotal(summary.getSubtotal());
        order.setDiscount(summary.getDiscount());
        order.setFinalTotal(summary.getFinalTotal());
        order.setOrderStatus("Confirmed (Academic Demo)");
        order.setOrderedAt(LocalDateTime.now());

        for (CartItemDto dto : summary.getItems()) {
            MedicineOrderItem item = new MedicineOrderItem();
            item.setMedicine(dto.getMedicine());
            item.setMedicineName(dto.getMedicine().getName());
            item.setUnitPrice(dto.getMedicine().getPrice());
            item.setQuantity(dto.getQuantity());
            item.setLineTotal(dto.getLineTotal());
            order.addItem(item);
        }

        return orderRepository.save(order);
    }

    @Override
    public List<MedicineOrder> getOrderHistory(Long patientId) {
        return orderRepository.findByPatientIdOrderByOrderedAtDesc(patientId);
    }

    @Override
    @Transactional
    public Subscription subscribeChronicCare(Patient patient, String planName, String conditionFocus) {
        Subscription sub = new Subscription();
        sub.setPatient(patient);
        sub.setPlanName(planName);
        sub.setConditionFocus(conditionFocus);
        sub.setDiscountPercent(20);
        sub.setDeliveryFrequency("Monthly Auto-Refill");
        sub.setStatus("Active");
        sub.setSubscribedAt(LocalDateTime.now());
        return subscriptionRepository.save(sub);
    }

    @Override
    public List<Subscription> getSubscriptions(Long patientId) {
        return subscriptionRepository.findByPatientIdOrderBySubscribedAtDesc(patientId);
    }

    @Override
    public boolean hasActiveSubscription(Long patientId) {
        return patientId != null && subscriptionRepository.existsByPatientIdAndStatus(patientId, "Active");
    }
}
