package com.vitalcare.controller;

import com.vitalcare.model.Patient;
import com.vitalcare.service.AppointmentService;
import com.vitalcare.service.AuthService;
import com.vitalcare.service.ProfileService;
import com.vitalcare.service.ReminderService;
import com.vitalcare.util.GreetingUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController extends BaseController {

    private final AppointmentService appointmentService;
    private final ReminderService reminderService;
    private final ProfileService profileService;

    public DashboardController(AuthService authService,
                               AppointmentService appointmentService,
                               ReminderService reminderService,
                               ProfileService profileService) {
        super(authService);
        this.appointmentService = appointmentService;
        this.reminderService = reminderService;
        this.profileService = profileService;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Patient patient = getLoggedInPatient(session);
        model.addAttribute("activePage", "dashboard");
        model.addAttribute("patient", patient);
        model.addAttribute("greeting", GreetingUtil.getTimeGreeting());
        model.addAttribute("appointments", appointmentService.getAppointmentsForPatient(patient.getId()));
        model.addAttribute("reminders", reminderService.getRemindersForPatient(patient.getId(), "All"));
        model.addAttribute("healthSummary", profileService.getHealthSummary(patient.getId()));
        return "dashboard";
    }
}
