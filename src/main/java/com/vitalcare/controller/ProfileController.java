package com.vitalcare.controller;

import com.vitalcare.dto.ProfileUpdateDto;
import com.vitalcare.model.Patient;
import com.vitalcare.service.AuthService;
import com.vitalcare.service.ProfileService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
public class ProfileController extends BaseController {

    private final ProfileService profileService;

    public ProfileController(AuthService authService, ProfileService profileService) {
        super(authService);
        this.profileService = profileService;
    }

    @GetMapping
    public String profilePage(HttpSession session, Model model) {
        Patient patient = getLoggedInPatient(session);
        ProfileUpdateDto dto = new ProfileUpdateDto();
        dto.setFullName(patient.getFullName());
        dto.setAge(patient.getAge());
        dto.setGender(patient.getGender());
        dto.setBloodGroup(patient.getBloodGroup());
        dto.setMobileNumber(patient.getMobileNumber());
        dto.setMedicalConditions(patient.getMedicalConditions());

        model.addAttribute("activePage", "profile");
        model.addAttribute("patient", patient);
        model.addAttribute("profileUpdateDto", dto);
        model.addAttribute("healthSummary", profileService.getHealthSummary(patient.getId()));
        return "profile";
    }

    @PostMapping("/update")
    public String updateProfile(@Valid @ModelAttribute("profileUpdateDto") ProfileUpdateDto dto,
                                BindingResult bindingResult,
                                HttpSession session,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        Patient patient = getLoggedInPatient(session);
        if (bindingResult.hasErrors()) {
            model.addAttribute("activePage", "profile");
            model.addAttribute("patient", patient);
            model.addAttribute("healthSummary", profileService.getHealthSummary(patient.getId()));
            return "profile";
        }
        profileService.updateProfile(patient.getId(), dto);
        redirectAttributes.addFlashAttribute("successMessage", "Your health profile has been updated in MySQL.");
        return "redirect:/profile";
    }
}
