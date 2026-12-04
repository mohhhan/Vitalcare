package com.vitalcare.controller;

import com.vitalcare.model.MedicineReminder;
import com.vitalcare.model.Patient;
import com.vitalcare.service.AuthService;
import com.vitalcare.service.ReminderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reminders")
public class ReminderController extends BaseController {

    private final ReminderService reminderService;

    public ReminderController(AuthService authService, ReminderService reminderService) {
        super(authService);
        this.reminderService = reminderService;
    }

    @GetMapping
    public String remindersPage(@RequestParam(defaultValue = "All") String filter,
                                @RequestParam(required = false) Long editId,
                                HttpSession session, Model model) {
        Patient patient = getLoggedInPatient(session);
        model.addAttribute("activePage", "reminders");
        model.addAttribute("patient", patient);
        model.addAttribute("filter", filter);
        model.addAttribute("reminders", reminderService.getRemindersForPatient(patient.getId(), filter));
        if (editId != null) {
            MedicineReminder editing = reminderService.getReminderForPatient(editId, patient.getId());
            model.addAttribute("editingReminder", editing);
        }
        return "reminders";
    }

    @PostMapping("/add")
    public String addReminder(@RequestParam String medicineName,
                              @RequestParam String dosage,
                              @RequestParam String frequency,
                              @RequestParam String reminderTimes,
                              @RequestParam String mealInstruction,
                              @RequestParam String duration,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        Patient patient = getLoggedInPatient(session);
        reminderService.createReminder(patient, medicineName, dosage, frequency, reminderTimes, mealInstruction, duration);
        redirectAttributes.addFlashAttribute("successMessage", "Medicine reminder added for " + medicineName + ".");
        return "redirect:/reminders";
    }

    @PostMapping("/{id}/update")
    public String updateReminder(@PathVariable Long id,
                                 @RequestParam String medicineName,
                                 @RequestParam String dosage,
                                 @RequestParam String frequency,
                                 @RequestParam String reminderTimes,
                                 @RequestParam String mealInstruction,
                                 @RequestParam String duration,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Patient patient = getLoggedInPatient(session);
        reminderService.updateReminder(id, patient.getId(), medicineName, dosage, frequency,
                reminderTimes, mealInstruction, duration);
        redirectAttributes.addFlashAttribute("successMessage", "Medicine reminder updated.");
        return "redirect:/reminders";
    }

    @PostMapping("/{id}/taken")
    public String markTaken(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        Patient patient = getLoggedInPatient(session);
        reminderService.markAsTaken(id, patient.getId());
        redirectAttributes.addFlashAttribute("successMessage", "Medicine marked as Taken.");
        return "redirect:/reminders";
    }

    @PostMapping("/{id}/pending")
    public String markPending(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        Patient patient = getLoggedInPatient(session);
        reminderService.markAsPending(id, patient.getId());
        redirectAttributes.addFlashAttribute("successMessage", "Medicine marked as Pending.");
        return "redirect:/reminders";
    }

    @PostMapping("/{id}/delete")
    public String deleteReminder(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        Patient patient = getLoggedInPatient(session);
        reminderService.deleteReminder(id, patient.getId());
        redirectAttributes.addFlashAttribute("successMessage", "Medicine reminder deleted.");
        return "redirect:/reminders";
    }
}
