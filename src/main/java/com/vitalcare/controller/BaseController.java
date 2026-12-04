package com.vitalcare.controller;

import com.vitalcare.config.AuthInterceptor;
import com.vitalcare.exception.UnauthorizedAccessException;
import com.vitalcare.model.Patient;
import com.vitalcare.service.AuthService;
import jakarta.servlet.http.HttpSession;

/**
 * Abstract base controller providing authenticated patient lookup from HttpSession.
 */
public abstract class BaseController {

    protected final AuthService authService;

    protected BaseController(AuthService authService) {
        this.authService = authService;
    }

    protected Patient getLoggedInPatient(HttpSession session) {
        Long patientId = (Long) session.getAttribute(AuthInterceptor.SESSION_PATIENT_ID);
        if (patientId == null) {
            throw new UnauthorizedAccessException("Please sign in to access VitalCare.");
        }
        return authService.getPatientById(patientId);
    }
}
