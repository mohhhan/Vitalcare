package com.vitalcare.controller;

import com.vitalcare.dto.OrderSummaryDto;
import com.vitalcare.model.MedicineOrder;
import com.vitalcare.model.Patient;
import com.vitalcare.service.AuthService;
import com.vitalcare.service.MedicineOrderService;
import jakarta.servlet.http.HttpSession;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/orders")
public class MedicineOrderController extends BaseController {

    private static final String SESSION_CART_KEY = "VITALCARE_MEDICINE_CART";

    private final MedicineOrderService orderService;

    public MedicineOrderController(AuthService authService, MedicineOrderService orderService) {
        super(authService);
        this.orderService = orderService;
    }

    @SuppressWarnings("unchecked")
    private Map<Long, Integer> getCart(HttpSession session) {
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute(SESSION_CART_KEY);
        if (cart == null) {
            cart = new LinkedHashMap<>();
            session.setAttribute(SESSION_CART_KEY, cart);
        }
        return cart;
    }

    @GetMapping
    public String ordersPage(HttpSession session, Model model) {
        Patient patient = getLoggedInPatient(session);
        Map<Long, Integer> cart = getCart(session);
        OrderSummaryDto summary = orderService.calculateOrderSummary(cart, patient.getId());

        model.addAttribute("activePage", "orders");
        model.addAttribute("patient", patient);
        model.addAttribute("medicines", orderService.getAllMedicines());
        model.addAttribute("orderSummary", summary);
        model.addAttribute("orderHistory", orderService.getOrderHistory(patient.getId()));
        model.addAttribute("subscriptions", orderService.getSubscriptions(patient.getId()));
        model.addAttribute("hasActiveSubscription", orderService.hasActiveSubscription(patient.getId()));
        return "orders";
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long medicineId, HttpSession session, RedirectAttributes redirectAttributes) {
        getLoggedInPatient(session);
        Map<Long, Integer> cart = getCart(session);
        cart.put(medicineId, cart.getOrDefault(medicineId, 0) + 1);
        redirectAttributes.addFlashAttribute("successMessage", "Medicine added to your cart.");
        return "redirect:/orders";
    }

    @PostMapping("/cart/decrease")
    public String decreaseQuantity(@RequestParam Long medicineId, HttpSession session) {
        getLoggedInPatient(session);
        Map<Long, Integer> cart = getCart(session);
        int current = cart.getOrDefault(medicineId, 0);
        if (current <= 1) {
            cart.remove(medicineId);
        } else {
            cart.put(medicineId, current - 1);
        }
        return "redirect:/orders";
    }

    @PostMapping("/cart/remove")
    public String removeFromCart(@RequestParam Long medicineId, HttpSession session) {
        getLoggedInPatient(session);
        getCart(session).remove(medicineId);
        return "redirect:/orders";
    }

    @PostMapping("/place")
    public String placeOrder(HttpSession session, RedirectAttributes redirectAttributes) {
        Patient patient = getLoggedInPatient(session);
        Map<Long, Integer> cart = getCart(session);
        try {
            MedicineOrder order = orderService.placeOrder(patient, cart);
            cart.clear();
            redirectAttributes.addFlashAttribute("successMessage",
                    "Academic Demo Order confirmed! Order ID: " + order.getOrderCode()
                            + " | Final Total: ₹" + order.getFinalTotal());
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/orders";
    }

    @PostMapping("/subscribe")
    public String subscribe(@RequestParam String planName,
                            @RequestParam String conditionFocus,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        Patient patient = getLoggedInPatient(session);
        orderService.subscribeChronicCare(patient, planName, conditionFocus);
        redirectAttributes.addFlashAttribute("successMessage",
                "Subscribed to " + planName + " (20% demonstration discount is now active on your cart!).");
        return "redirect:/orders";
    }
}
