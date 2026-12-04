package com.vitalcare.controller;

import com.vitalcare.model.Patient;
import com.vitalcare.model.Prescription;
import com.vitalcare.service.AuthService;
import com.vitalcare.service.PrescriptionService;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/prescriptions")
public class PrescriptionController extends BaseController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(AuthService authService, PrescriptionService prescriptionService) {
        super(authService);
        this.prescriptionService = prescriptionService;
    }

    @GetMapping
    public String prescriptionsPage(HttpSession session, Model model) {
        Patient patient = getLoggedInPatient(session);
        model.addAttribute("activePage", "prescriptions");
        model.addAttribute("patient", patient);
        model.addAttribute("prescriptions", prescriptionService.getPrescriptionsForPatient(patient.getId()));
        model.addAttribute("todayDate", LocalDate.now());
        return "prescriptions";
    }

    @PostMapping("/create")
    public String createPrescription(@RequestParam String doctorName,
                                     @RequestParam String diagnosis,
                                     @RequestParam String medicines,
                                     @RequestParam(required = false) String prescriptionNotes,
                                     @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate prescriptionDate,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        Patient patient = getLoggedInPatient(session);
        Prescription rx = prescriptionService.createPrescription(
                patient, doctorName, diagnosis, medicines, prescriptionNotes, prescriptionDate);
        redirectAttributes.addFlashAttribute("successMessage",
                "Digital Prescription created with QR Token: " + rx.getQrCodeToken());
        return "redirect:/prescriptions";
    }

    @GetMapping("/{id}/qr/download")
    public ResponseEntity<byte[]> downloadQr(@PathVariable Long id, HttpSession session) {
        Patient patient = getLoggedInPatient(session);
        byte[] pngBytes = prescriptionService.getPrescriptionQrPng(id, patient.getId());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=vitalcare-rx-" + id + ".png")
                .contentType(MediaType.IMAGE_PNG)
                .body(pngBytes);
    }

    @PostMapping("/scan-token")
    public String verifyByToken(@RequestParam String qrToken, HttpSession session, Model model) {
        Patient patient = getLoggedInPatient(session);
        model.addAttribute("activePage", "prescriptions");
        model.addAttribute("patient", patient);
        model.addAttribute("prescriptions", prescriptionService.getPrescriptionsForPatient(patient.getId()));
        model.addAttribute("todayDate", LocalDate.now());
        try {
            Prescription verified = prescriptionService.verifyPrescriptionByToken(qrToken, patient.getId());
            model.addAttribute("verifiedPrescription", verified);
            model.addAttribute("successMessage", "QR Code verified successfully for your account.");
        } catch (Exception ex) {
            model.addAttribute("errorMessage", ex.getMessage());
        }
        return "prescriptions";
    }

    @PostMapping("/scan-image")
    public String verifyByImage(@RequestParam("qrFile") MultipartFile qrFile, HttpSession session, Model model) {
        Patient patient = getLoggedInPatient(session);
        model.addAttribute("activePage", "prescriptions");
        model.addAttribute("patient", patient);
        model.addAttribute("prescriptions", prescriptionService.getPrescriptionsForPatient(patient.getId()));
        model.addAttribute("todayDate", LocalDate.now());
        try {
            if (qrFile == null || qrFile.isEmpty()) {
                throw new IllegalArgumentException("Please select a QR code PNG/JPG image to scan.");
            }
            Prescription verified = prescriptionService.verifyPrescriptionByQrImage(
                    qrFile.getInputStream(), patient.getId());
            model.addAttribute("verifiedPrescription", verified);
            model.addAttribute("successMessage", "Uploaded QR image decoded and verified successfully.");
        } catch (Exception ex) {
            model.addAttribute("errorMessage", ex.getMessage());
        }
        return "prescriptions";
    }
}
