package com.vitalcare.controller;

import com.vitalcare.config.AuthInterceptor;
import com.vitalcare.dto.LoginDto;
import com.vitalcare.dto.RegistrationDto;
import com.vitalcare.exception.DuplicateEmailException;
import com.vitalcare.exception.InvalidCredentialsException;
import com.vitalcare.model.Patient;
import com.vitalcare.service.AuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/")
    public String home(HttpSession session) {
        if (session.getAttribute(AuthInterceptor.SESSION_PATIENT_ID) != null) {
            return "redirect:/dashboard";
        }
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String showLoginForm(@RequestParam(required = false) Boolean authRequired,
                                HttpSession session, Model model) {
        if (session.getAttribute(AuthInterceptor.SESSION_PATIENT_ID) != null) {
            return "redirect:/dashboard";
        }
        if (!model.containsAttribute("loginDto")) {
            model.addAttribute("loginDto", new LoginDto());
        }
        if (Boolean.TRUE.equals(authRequired)) {
            model.addAttribute("errorMessage", "Please sign in to access your VitalCare dashboard.");
        }
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(@Valid @ModelAttribute("loginDto") LoginDto loginDto,
                               BindingResult bindingResult,
                               HttpSession session,
                               Model model) {
        if (bindingResult.hasErrors()) {
            return "login";
        }
        try {
            Patient patient = authService.authenticate(loginDto.getEmail(), loginDto.getPassword());
            session.setAttribute(AuthInterceptor.SESSION_PATIENT_ID, patient.getId());
            return "redirect:/dashboard";
        } catch (InvalidCredentialsException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "login";
        }
    }

    @GetMapping("/register")
    public String showRegisterForm(HttpSession session, Model model) {
        if (session.getAttribute(AuthInterceptor.SESSION_PATIENT_ID) != null) {
            return "redirect:/dashboard";
        }
        if (!model.containsAttribute("registrationDto")) {
            model.addAttribute("registrationDto", new RegistrationDto());
        }
        return "register";
    }

    @PostMapping("/register")
    public String processRegistration(@Valid @ModelAttribute("registrationDto") RegistrationDto registrationDto,
                                      BindingResult bindingResult,
                                      RedirectAttributes redirectAttributes,
                                      Model model) {
        if (bindingResult.hasErrors()) {
            return "register";
        }
        try {
            authService.registerPatient(registrationDto);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Registration successful! Please sign in with your email and password.");
            return "redirect:/login";
        } catch (DuplicateEmailException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "register";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("successMessage", "You have been logged out securely.");
        return "redirect:/login";
    }
}
