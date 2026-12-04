package com.vitalcare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vitalcare.dto.OrderSummaryDto;
import com.vitalcare.dto.RegistrationDto;
import com.vitalcare.exception.DuplicateEmailException;
import com.vitalcare.exception.InvalidCredentialsException;
import com.vitalcare.model.Appointment;
import com.vitalcare.model.Doctor;
import com.vitalcare.model.Medicine;
import com.vitalcare.model.MedicineReminder;
import com.vitalcare.model.Patient;
import com.vitalcare.model.Prescription;
import com.vitalcare.service.AppointmentService;
import com.vitalcare.service.AuthService;
import com.vitalcare.service.MedicineOrderService;
import com.vitalcare.service.PrescriptionService;
import com.vitalcare.service.ReminderService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests covering all core VitalCare services using an isolated H2 test database.
 */
@SpringBootTest
@Transactional
class VitalCareServiceTests {

    @Autowired
    private AuthService authService;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private ReminderService reminderService;

    @Autowired
    private PrescriptionService prescriptionService;

    @Autowired
    private MedicineOrderService medicineOrderService;

    private RegistrationDto buildRegistration(String email) {
        RegistrationDto dto = new RegistrationDto();
        dto.setFullName("Test Patient");
        dto.setAge(22);
        dto.setGender("Male");
        dto.setBloodGroup("O+");
        dto.setMobileNumber("9876543210");
        dto.setEmail(email);
        dto.setPassword("secret123");
        dto.setSelectedConditions(List.of("Diabetes"));
        return dto;
    }

    @Test
    void testPatientRegistrationAndPasswordHashing() {
        Patient saved = authService.registerPatient(buildRegistration("patient1@vitalcare.test"));
        assertNotNull(saved.getId());
        assertNotEquals("secret123", saved.getPasswordHash(), "Password must be BCrypt hashed");
        assertTrue(saved.getPasswordHash().startsWith("$2a$") || saved.getPasswordHash().startsWith("$2b$"));
    }

    @Test
    void testDuplicateEmailRejection() {
        authService.registerPatient(buildRegistration("duplicate@vitalcare.test"));
        assertThrows(DuplicateEmailException.class,
                () -> authService.registerPatient(buildRegistration("duplicate@vitalcare.test")));
    }

    @Test
    void testPasswordAuthentication() {
        authService.registerPatient(buildRegistration("auth@vitalcare.test"));
        Patient authenticated = authService.authenticate("auth@vitalcare.test", "secret123");
        assertEquals("Test Patient", authenticated.getFullName());

        assertThrows(InvalidCredentialsException.class,
                () -> authService.authenticate("auth@vitalcare.test", "wrongpass"));
    }

    @Test
    void testAppointmentCreation() {
        Patient patient = authService.registerPatient(buildRegistration("appt@vitalcare.test"));
        List<Doctor> doctors = appointmentService.getAllDoctors();
        assertTrue(doctors.size() >= 4);

        Appointment appt = appointmentService.bookAppointment(
                patient, doctors.get(0).getId(), LocalDate.now().plusDays(2), "11:00 AM", "Routine checkup");
        assertNotNull(appt.getId());
        assertEquals("Scheduled", appt.getStatus());
    }

    @Test
    void testReminderCreation() {
        Patient patient = authService.registerPatient(buildRegistration("rem@vitalcare.test"));
        MedicineReminder reminder = reminderService.createReminder(
                patient, "Metformin 500mg", "1 tablet", "Twice Daily", "08:00 AM, 08:00 PM", "After meals", "30 days");
        assertNotNull(reminder.getId());
        assertEquals("Pending", reminder.getStatus());
    }

    @Test
    void testPrescriptionQrGeneration() {
        Patient patient = authService.registerPatient(buildRegistration("rx@vitalcare.test"));
        Prescription rx = prescriptionService.createPrescription(
                patient, "Dr. Sneha Kapoor", "Mild Hypertension",
                "Amlodipine 5mg - Once daily", "Review in 1 month", LocalDate.now());
        assertNotNull(rx.getId());
        assertNotNull(rx.getQrCodeToken());
        assertNotNull(rx.getQrCodeBase64());
        assertTrue(rx.getQrCodeBase64().length() > 100);
    }

    @Test
    void testOrderTotalCalculationWithSubscriptionDiscount() {
        Patient patient = authService.registerPatient(buildRegistration("order@vitalcare.test"));
        List<Medicine> medicines = medicineOrderService.getAllMedicines();
        Medicine firstMed = medicines.get(0); // Metformin 500mg = 42.00

        // Without subscription: 2 * 42.00 = 84.00
        OrderSummaryDto noSub = medicineOrderService.calculateOrderSummary(Map.of(firstMed.getId(), 2), patient.getId());
        assertEquals(new BigDecimal("84.00"), noSub.getSubtotal());
        assertEquals(new BigDecimal("0.00"), noSub.getDiscount());
        assertEquals(new BigDecimal("84.00"), noSub.getFinalTotal());

        // With 20% Chronic Care subscription: 84.00 - 16.80 = 67.20
        medicineOrderService.subscribeChronicCare(patient, "Chronic Care Monthly Auto-Refill", "Diabetes Care Plan");
        OrderSummaryDto withSub = medicineOrderService.calculateOrderSummary(Map.of(firstMed.getId(), 2), patient.getId());
        assertEquals(new BigDecimal("84.00"), withSub.getSubtotal());
        assertEquals(new BigDecimal("16.80"), withSub.getDiscount());
        assertEquals(new BigDecimal("67.20"), withSub.getFinalTotal());
    }
}
