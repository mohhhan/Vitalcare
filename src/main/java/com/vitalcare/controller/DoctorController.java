package com.vitalcare.controller;

import com.vitalcare.model.Appointment;
import com.vitalcare.model.Doctor;
import com.vitalcare.model.Patient;
import com.vitalcare.service.AppointmentService;
import com.vitalcare.service.AuthService;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/doctors")
public class DoctorController extends BaseController {

    private final AppointmentService appointmentService;

    public DoctorController(AuthService authService, AppointmentService appointmentService) {
        super(authService);
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public String doctorDirectory(@RequestParam(required = false) Long selectedDoctorId,
                                  HttpSession session, Model model) {
        Patient patient = getLoggedInPatient(session);
        model.addAttribute("activePage", "doctors");
        model.addAttribute("patient", patient);
        model.addAttribute("doctors", appointmentService.getAllDoctors());
        model.addAttribute("appointments", appointmentService.getAppointmentsForPatient(patient.getId()));
        model.addAttribute("selectedDoctorId", selectedDoctorId);
        model.addAttribute("todayDate", LocalDate.now());
        return "doctors";
    }

    @PostMapping("/book")
    public String bookAppointment(@RequestParam Long doctorId,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate appointmentDate,
                                  @RequestParam String appointmentTime,
                                  @RequestParam(required = false) String consultationNotes,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        Patient patient = getLoggedInPatient(session);
        Appointment appt = appointmentService.bookAppointment(
                patient, doctorId, appointmentDate, appointmentTime, consultationNotes);
        redirectAttributes.addFlashAttribute("successMessage",
                "Appointment confirmed with " + appt.getDoctor().getFullName()
                        + " on " + appt.getAppointmentDate() + " at " + appt.getAppointmentTime() + ".");
        return "redirect:/doctors";
    }

    @PostMapping("/appointments/{id}/cancel")
    public String cancelAppointment(@PathVariable Long id,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        Patient patient = getLoggedInPatient(session);
        appointmentService.cancelAppointment(id, patient.getId());
        redirectAttributes.addFlashAttribute("successMessage", "Appointment has been cancelled.");
        return "redirect:/doctors";
    }

    @GetMapping("/video/{doctorId}")
    public String videoDemo(@PathVariable Long doctorId, HttpSession session, Model model) {
        Patient patient = getLoggedInPatient(session);
        Doctor doctor = appointmentService.getDoctorById(doctorId);
        model.addAttribute("activePage", "doctors");
        model.addAttribute("patient", patient);
        model.addAttribute("doctor", doctor);
        return "video-consultation";
    }
}
